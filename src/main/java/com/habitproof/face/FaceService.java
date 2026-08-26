package com.habitproof.face;

import com.habitproof.common.AppException;
import com.habitproof.common.CurrentUserProvider;
import com.habitproof.common.ErrorCode;
import com.habitproof.face.dto.FaceStatusResponse;
import com.habitproof.face.dto.ZepIrisInsertResponse;
import com.habitproof.user.UserEntity;
import com.habitproof.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FaceService {

    private final ZepIrisClient zepIrisClient;
    private final FaceEnrollmentRepository faceEnrollmentRepository;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;

    @Value("${app.zepiris.tenant}")
    private String tenant;

    @Value("${app.face.allow-re-enroll:false}")
    private boolean allowReEnroll;

    @Transactional
    public FaceStatusResponse enrollFace(MultipartFile file) {
        UserEntity user = currentUserProvider.getCurrentUser();

        // 1. Check if face already enrolled
        Optional<FaceEnrollmentEntity> existingEnrollmentOpt = faceEnrollmentRepository.findByUser(user);
        if (user.isFaceEnrolled() && existingEnrollmentOpt.isPresent() && !allowReEnroll) {
            throw new AppException(HttpStatus.CONFLICT, ErrorCode.FACE_ALREADY_ENROLLED, "Face is already enrolled for this user");
        }

        // 2. Call ZepIris insert face
        ZepIrisInsertResponse response = zepIrisClient.insertFace(user.getPublicId(), tenant, file);

        FaceEnrollmentEntity enrollment;
        if (existingEnrollmentOpt.isPresent()) {
            enrollment = existingEnrollmentOpt.get();
            enrollment.setZepirisFaceId(response.getFaceId() != null ? response.getFaceId() : user.getPublicId());
            enrollment.setStatus(FaceEnrollmentStatus.ENROLLED);
            enrollment.setEnrolledAt(LocalDateTime.now());
        } else {
            enrollment = FaceEnrollmentEntity.builder()
                    .user(user)
                    .zepirisFaceId(response.getFaceId() != null ? response.getFaceId() : user.getPublicId())
                    .tenant(tenant)
                    .status(FaceEnrollmentStatus.ENROLLED)
                    .enrolledAt(LocalDateTime.now())
                    .createdAt(LocalDateTime.now())
                    .build();
        }

        faceEnrollmentRepository.save(enrollment);

        // Update user record
        user.setFaceEnrolled(true);
        userRepository.save(user);

        return FaceStatusResponse.builder()
                .faceEnrolled(true)
                .status(FaceEnrollmentStatus.ENROLLED.name())
                .enrolledAt(enrollment.getEnrolledAt())
                .build();
    }

    @Transactional(readOnly = true)
    public FaceStatusResponse getFaceStatus() {
        UserEntity user = currentUserProvider.getCurrentUser();
        Optional<FaceEnrollmentEntity> enrollmentOpt = faceEnrollmentRepository.findByUser(user);

        if (enrollmentOpt.isPresent()) {
            FaceEnrollmentEntity enrollment = enrollmentOpt.get();
            return FaceStatusResponse.builder()
                    .faceEnrolled(user.isFaceEnrolled())
                    .status(enrollment.getStatus().name())
                    .enrolledAt(enrollment.getEnrolledAt())
                    .build();
        } else {
            return FaceStatusResponse.builder()
                    .faceEnrolled(false)
                    .status(null)
                    .enrolledAt(null)
                    .build();
        }
    }
}
