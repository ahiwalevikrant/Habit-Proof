package com.habitproof.timeline;

import com.habitproof.checkin.CheckInEntity;
import com.habitproof.checkin.CheckInRepository;
import com.habitproof.checkin.dto.CheckInResponse;
import com.habitproof.common.CurrentUserProvider;
import com.habitproof.habit.HabitEntity;
import com.habitproof.habit.HabitService;
import com.habitproof.streak.HabitStreakEntity;
import com.habitproof.streak.HabitStreakRepository;
import com.habitproof.timeline.dto.TimelineResponse;
import com.habitproof.user.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TimelineService {

    private final HabitService habitService;
    private final CheckInRepository checkInRepository;
    private final HabitStreakRepository habitStreakRepository;
    private final CurrentUserProvider currentUserProvider;

    @Transactional(readOnly = true)
    public TimelineResponse getHabitTimeline(Long habitId) {
        UserEntity user = currentUserProvider.getCurrentUser();
        // Verifies ownership and existence
        HabitEntity habit = habitService.getActiveOrPausedHabit(habitId);

        // Fetch streaks
        int currentStreak = 0;
        int longestStreak = 0;
        var streakOpt = habitStreakRepository.findByHabit(habit);
        if (streakOpt.isPresent()) {
            HabitStreakEntity streak = streakOpt.get();
            currentStreak = streak.getCurrentStreak();
            longestStreak = streak.getLongestStreak();
        }

        // Fetch check-ins
        List<CheckInResponse> checkIns = checkInRepository.findAllByHabitOrderByCheckInDateDesc(habit).stream()
                .map(this::mapToCheckInResponse)
                .toList();

        return TimelineResponse.builder()
                .habitId(habit.getId())
                .title(habit.getTitle())
                .currentStreak(currentStreak)
                .longestStreak(longestStreak)
                .checkIns(checkIns)
                .build();
    }

    private CheckInResponse mapToCheckInResponse(CheckInEntity checkIn) {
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
