package com.habitproof.dashboard;

import com.habitproof.checkin.CheckInRepository;
import com.habitproof.checkin.VerificationStatus;
import com.habitproof.common.CurrentUserProvider;
import com.habitproof.dashboard.dto.DashboardResponse;
import com.habitproof.dashboard.dto.TodayHabitSummary;
import com.habitproof.habit.HabitEntity;
import com.habitproof.habit.HabitRepository;
import com.habitproof.habit.HabitStatus;
import com.habitproof.streak.HabitStreakEntity;
import com.habitproof.streak.HabitStreakRepository;
import com.habitproof.user.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final HabitRepository habitRepository;
    private final CheckInRepository checkInRepository;
    private final HabitStreakRepository habitStreakRepository;
    private final CurrentUserProvider currentUserProvider;

    @Transactional(readOnly = true)
    public DashboardResponse getDashboardSummary() {
        UserEntity user = currentUserProvider.getCurrentUser();
        LocalDate today = LocalDate.now();

        // 1. Get all active and paused habits (exclude deleted)
        List<HabitEntity> habits = habitRepository.findAllByUser(user).stream()
                .filter(h -> h.getStatus() != HabitStatus.DELETED)
                .toList();

        int totalHabits = habits.size();
        int completedToday = 0;
        List<TodayHabitSummary> todayHabits = new ArrayList<>();

        for (HabitEntity habit : habits) {
            // Only count ACTIVE habits for "today's list" (paused habits don't need check-in today)
            if (habit.getStatus() == HabitStatus.ACTIVE) {
                boolean completed = checkInRepository.existsByHabitAndUserAndCheckInDateAndVerificationStatus(
                        habit, user, today, VerificationStatus.VERIFIED);
                
                if (completed) {
                    completedToday++;
                }

                int currentStreak = habitStreakRepository.findByHabit(habit)
                        .map(HabitStreakEntity::getCurrentStreak)
                        .orElse(0);

                todayHabits.add(TodayHabitSummary.builder()
                        .habitId(habit.getId())
                        .title(habit.getTitle())
                        .completedToday(completed)
                        .currentStreak(currentStreak)
                        .build());
            }
        }

        // Active habits that haven't been completed today
        int activeHabitsCount = (int) habits.stream().filter(h -> h.getStatus() == HabitStatus.ACTIVE).count();
        int pendingToday = Math.max(0, activeHabitsCount - completedToday);

        // Fetch best streak across all user habits
        int bestStreak = habitStreakRepository.findBestStreakByUser(user);

        return DashboardResponse.builder()
                .totalHabits(totalHabits)
                .completedToday(completedToday)
                .pendingToday(pendingToday)
                .bestStreak(bestStreak)
                .todayHabits(todayHabits)
                .build();
    }
}
