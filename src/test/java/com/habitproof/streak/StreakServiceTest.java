package com.habitproof.streak;

import com.habitproof.habit.HabitEntity;
import com.habitproof.user.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StreakServiceTest {

    @Mock
    private HabitStreakRepository habitStreakRepository;

    @InjectMocks
    private StreakService streakService;

    private UserEntity user;
    private HabitEntity habit;

    @BeforeEach
    void setUp() {
        user = UserEntity.builder().publicId("user-uuid").email("test@example.com").build();
        habit = HabitEntity.builder().title("Daily Run").user(user).build();
        habit.setId(1L);
    }

    @Test
    void updateStreak_WhenNoStreakExists_ShouldCreateNewStreak() {
        LocalDate today = LocalDate.now();
        when(habitStreakRepository.findByHabit(habit)).thenReturn(Optional.empty());
        when(habitStreakRepository.save(any(HabitStreakEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        HabitStreakEntity result = streakService.updateStreak(user, habit, today);

        assertNotNull(result);
        assertEquals(1, result.getCurrentStreak());
        assertEquals(1, result.getLongestStreak());
        assertEquals(today, result.getLastCheckInDate());
        assertEquals(habit, result.getHabit());
        assertEquals(user, result.getUser());
        verify(habitStreakRepository, times(1)).save(any(HabitStreakEntity.class));
    }

    @Test
    void updateStreak_WhenCheckInIsSameDay_ShouldNotChangeStreak() {
        LocalDate today = LocalDate.now();
        HabitStreakEntity existingStreak = HabitStreakEntity.builder()
                .habit(habit)
                .user(user)
                .currentStreak(3)
                .longestStreak(5)
                .lastCheckInDate(today)
                .build();

        when(habitStreakRepository.findByHabit(habit)).thenReturn(Optional.of(existingStreak));

        HabitStreakEntity result = streakService.updateStreak(user, habit, today);

        assertEquals(3, result.getCurrentStreak());
        assertEquals(5, result.getLongestStreak());
        assertEquals(today, result.getLastCheckInDate());
        verify(habitStreakRepository, never()).save(any());
    }

    @Test
    void updateStreak_WhenCheckInIsConsecutiveDay_ShouldIncrementStreak() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        LocalDate today = LocalDate.now();
        HabitStreakEntity existingStreak = HabitStreakEntity.builder()
                .habit(habit)
                .user(user)
                .currentStreak(2)
                .longestStreak(2)
                .lastCheckInDate(yesterday)
                .build();

        when(habitStreakRepository.findByHabit(habit)).thenReturn(Optional.of(existingStreak));
        when(habitStreakRepository.save(any(HabitStreakEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        HabitStreakEntity result = streakService.updateStreak(user, habit, today);

        assertEquals(3, result.getCurrentStreak());
        assertEquals(3, result.getLongestStreak());
        assertEquals(today, result.getLastCheckInDate());
        verify(habitStreakRepository, times(1)).save(existingStreak);
    }

    @Test
    void updateStreak_WhenCheckInIsBroken_ShouldResetStreakTo1() {
        LocalDate lastCheckIn = LocalDate.now().minusDays(3);
        LocalDate today = LocalDate.now();
        HabitStreakEntity existingStreak = HabitStreakEntity.builder()
                .habit(habit)
                .user(user)
                .currentStreak(4)
                .longestStreak(10)
                .lastCheckInDate(lastCheckIn)
                .build();

        when(habitStreakRepository.findByHabit(habit)).thenReturn(Optional.of(existingStreak));
        when(habitStreakRepository.save(any(HabitStreakEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        HabitStreakEntity result = streakService.updateStreak(user, habit, today);

        assertEquals(1, result.getCurrentStreak());
        assertEquals(10, result.getLongestStreak()); // Longest remains unchanged
        assertEquals(today, result.getLastCheckInDate());
        verify(habitStreakRepository, times(1)).save(existingStreak);
    }
}
