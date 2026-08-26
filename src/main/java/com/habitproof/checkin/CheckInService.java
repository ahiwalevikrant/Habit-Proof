package com.habitproof.checkin;

import com.habitproof.checkin.dto.CheckInResponse;
import com.habitproof.common.AppException;
import com.habitproof.common.CurrentUserProvider;
import com.habitproof.common.ErrorCode;
import com.habitproof.face.ZepIrisClient;
import com.habitproof.face.dto.ZepIrisSearchResponse;
import com.habitproof.habit.HabitEntity;
import com.habitproof.habit.HabitService;
import com.habitproof.habit.HabitStatus;
import com.habitproof.storage.StorageService;
import com.habitproof.streak.StreakService;
import com.habitproof.user.UserEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CheckInService {

    private final HabitService habitService;
    private final ZepIrisClient zepIrisClient;
    private final StorageService storageService;
    private final StreakService streakService;
    private final CheckInRepository checkInRepository;
    private final CurrentUserProvider currentUserProvider;

    @Value("${app.zepiris.tenant}")
    private String tenant;

    @Value("${app.face.match-threshold}")
    private BigDecimal matchThreshold;

    @Transactional
    public CheckInResponse createCheckIn(Long habitId, MultipartFile file, String note) {
        UserEntity user = currentUserProvider.getCurrentUser();
        HabitEntity habit = habitService.getActiveOrPausedHabit(habitId);
        LocalDate today = LocalDate.now();

        // 1. Reject if habit is not active
        if (habit.getStatus() != HabitStatus.ACTIVE) {
            throw new AppException(HttpStatus.BAD_REQUEST, ErrorCode.HABIT_NOT_ACTIVE, "Cannot check in to a paused or inactive habit");
        }

        // 2. Reject if verified check-in already exists for today
        boolean alreadyCheckedIn = checkInRepository.existsByHabitAndUserAndCheckInDateAndVerificationStatus(
                habit, user, today, VerificationStatus.VERIFIED);
        if (alreadyCheckedIn) {
            throw new AppException(HttpStatus.CONFLICT, ErrorCode.CHECKIN_ALREADY_EXISTS, "Already verified a check-in for today");
        }

        // Initialize defaults
        VerificationStatus verificationStatus = VerificationStatus.VERIFIED;
        QualityStatus qualityStatus = QualityStatus.PASSED;
        BigDecimal matchScore = null;
        String objectKey = null;
        String imageUrl = null;

        // 3. Process image upload and face verification if selfie is required
        if (habit.isRequiresSelfie()) {
            // Reject if user hasn't enrolled their face yet
            if (!user.isFaceEnrolled()) {
                throw new AppException(HttpStatus.BAD_REQUEST, ErrorCode.FACE_NOT_ENROLLED, "User face must be enrolled before checking in");
            }

            if (file == null || file.isEmpty()) {
                throw new AppException(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_FILE, "Selfie image file is required for this habit");
            }

            // Upload photo to storage
            objectKey = storageService.uploadFile(file, "checkins/" + user.getPublicId());
            imageUrl = storageService.getPublicUrl(objectKey);

            try {
                // Call ZepIris face search with user public ID
                ZepIrisSearchResponse searchResponse = zepIrisClient.searchFace(user.getPublicId(), tenant, file, 5, matchThreshold);
                
                // Evaluate quality checks first
                if (searchResponse.getQualityPassed() != null && !searchResponse.getQualityPassed()) {
                    verificationStatus = VerificationStatus.FAILED_QUALITY;
                    
                    if (searchResponse.getBlurPassed() != null && !searchResponse.getBlurPassed()) {
                        qualityStatus = QualityStatus.FAILED_BLUR;
                    } else if (searchResponse.getSpoofPassed() != null && !searchResponse.getSpoofPassed()) {
                        qualityStatus = QualityStatus.FAILED_SPOOF;
                    } else if (searchResponse.getNsfwPassed() != null && !searchResponse.getNsfwPassed()) {
                        qualityStatus = QualityStatus.FAILED_NSFW;
                    } else {
                        qualityStatus = QualityStatus.UNKNOWN;
                    }
                } else {
                    // Evaluate matches
                    boolean matched = false;
                    if (searchResponse.getMatches() != null && !searchResponse.getMatches().isEmpty()) {
                        // Find the best match matching user public_id
                        ZepIrisSearchResponse.Match bestMatch = null;
                        for (ZepIrisSearchResponse.Match match : searchResponse.getMatches()) {
                            if (match.getId().equals(user.getPublicId())) {
                                if (bestMatch == null || match.getScore() > bestMatch.getScore()) {
                                    bestMatch = match;
                                }
                            }
                        }

                        if (bestMatch != null && bestMatch.getScore() >= matchThreshold.doubleValue()) {
                            matched = true;
                            matchScore = BigDecimal.valueOf(bestMatch.getScore());
                        } else if (bestMatch != null) {
                            matchScore = BigDecimal.valueOf(bestMatch.getScore());
                        }
                    }

                    if (matched) {
                        verificationStatus = VerificationStatus.VERIFIED;
                    } else {
                        verificationStatus = VerificationStatus.REJECTED;
                    }
                }
            } catch (AppException e) {
                if (ErrorCode.FACE_SERVICE_UNAVAILABLE.equals(e.getErrorCode())) {
                    verificationStatus = VerificationStatus.ZEPIRIS_UNAVAILABLE;
                    qualityStatus = QualityStatus.UNKNOWN;
                } else {
                    throw e;
                }
            }
        } else {
            // No selfie required, optional image upload if file is provided
            if (file != null && !file.isEmpty()) {
                objectKey = storageService.uploadFile(file, "checkins/" + user.getPublicId());
                imageUrl = storageService.getPublicUrl(objectKey);
            }
        }

        // 4. Save check-in details
        CheckInEntity checkIn = CheckInEntity.builder()
                .habit(habit)
                .user(user)
                .imageUrl(imageUrl)
                .objectKey(objectKey)
                .note(note)
                .checkInDate(today)
                .verificationStatus(verificationStatus)
                .faceMatchScore(matchScore)
                .qualityStatus(qualityStatus)
                .build();

        // If a check-in record for today already exists (e.g. previous rejected attempt), update it or replace it
        checkInRepository.findByHabitAndUserAndCheckInDate(habit, user, today)
                .ifPresent(existing -> checkIn.setId(existing.getId()));

        checkInRepository.save(checkIn);

        // 5. Update streak if check-in is successfully VERIFIED
        if (verificationStatus == VerificationStatus.VERIFIED) {
            streakService.updateStreak(user, habit, today);
        }

        return mapToResponse(checkIn);
    }

    @Transactional(readOnly = true)
    public List<CheckInResponse> getCheckInsForHabit(Long habitId) {
        HabitEntity habit = habitService.getActiveOrPausedHabit(habitId);
        return checkInRepository.findAllByHabitOrderByCheckInDateDesc(habit).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private CheckInResponse mapToResponse(CheckInEntity checkIn) {
        return CheckInResponse.builder()
                .id(checkIn.getId())
                .habitId(checkIn.getHabit().getId())
                .imageUrl(checkIn.getImageUrl())
                .note(checkIn.getNote())
                .checkInDate(checkIn.getCheckInDate())
                .verificationStatus(checkIn.getVerificationStatus().name())
                .faceMatchScore(checkIn.getFaceMatchScore())
                .qualityStatus(checkIn.getQualityStatus() != null ? checkIn.getQualityStatus().name() : null)
                .createdAt(checkIn.getCreatedAt())
                .build();
    }
}
