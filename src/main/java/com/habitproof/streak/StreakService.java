package com.habitproof.streak;

import com.habitproof.habit.HabitEntity;
import com.habitproof.user.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StreakService {

    private final HabitStreakRepository habitStreakRepository;

    @Transactional
    public HabitStreakEntity updateStreak(UserEntity user, HabitEntity habit, LocalDate checkInDate) {
        Optional<HabitStreakEntity> streakOpt = habitStreakRepository.findByHabit(habit);

        if (streakOpt.isEmpty()) {
            HabitStreakEntity newStreak = HabitStreakEntity.builder()
                    .habit(habit)
                    .user(user)
                    .currentStreak(1)
                    .longestStreak(1)
                    .lastCheckInDate(checkInDate)
                    .build();
            return habitStreakRepository.save(newStreak);
        }

        HabitStreakEntity streak = streakOpt.get();
        LocalDate lastDate = streak.getLastCheckInDate();

        if (lastDate != null) {
            if (lastDate.equals(checkInDate)) {
                // Already checked in today, no change
                return streak;
            } else if (lastDate.equals(checkInDate.minusDays(1))) {
                // Checked in yesterday, increment current streak
                streak.setCurrentStreak(streak.getCurrentStreak() + 1);
            } else {
                // Streak broken, reset to 1
                streak.setCurrentStreak(1);
            }
        } else {
            // First ever check-in
            streak.setCurrentStreak(1);
        }

        streak.setLongestStreak(Math.max(streak.getLongestStreak(), streak.getCurrentStreak()));
        streak.setLastCheckInDate(checkInDate);

        return habitStreakRepository.save(streak);
    }
}
