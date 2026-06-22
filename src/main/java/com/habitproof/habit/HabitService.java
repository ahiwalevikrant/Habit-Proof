package com.habitproof.habit;

import com.habitproof.common.AppException;
import com.habitproof.common.CurrentUserProvider;
import com.habitproof.common.ErrorCode;
import com.habitproof.habit.dto.CreateHabitRequest;
import com.habitproof.habit.dto.HabitResponse;
import com.habitproof.habit.dto.UpdateHabitRequest;
import com.habitproof.user.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HabitService {

    private final HabitRepository habitRepository;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public HabitResponse createHabit(CreateHabitRequest request) {
        UserEntity user = currentUserProvider.getCurrentUser();

        HabitEntity habit = HabitEntity.builder()
                .user(user)
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .frequencyType(FrequencyType.DAILY)
                .requiresSelfie(request.isRequiresSelfie())
                .status(HabitStatus.ACTIVE)
                .startDate(request.getStartDate())
                .build();

        habitRepository.save(habit);

        return mapToResponse(habit);
    }

    @Transactional(readOnly = true)
    public List<HabitResponse> listHabits() {
        UserEntity user = currentUserProvider.getCurrentUser();
        
        // Return non-deleted habits
        return habitRepository.findAllByUser(user).stream()
                .filter(h -> h.getStatus() != HabitStatus.DELETED)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public HabitResponse getHabitDetail(Long habitId) {
        HabitEntity habit = getActiveOrPausedHabit(habitId);
        return mapToResponse(habit);
    }

    @Transactional
    public HabitResponse updateHabit(Long habitId, UpdateHabitRequest request) {
        HabitEntity habit = getActiveOrPausedHabit(habitId);

        habit.setTitle(request.getTitle());
        habit.setDescription(request.getDescription());
        habit.setCategory(request.getCategory());
        habit.setRequiresSelfie(request.isRequiresSelfie());
        habit.setStatus(request.getStatus());

        habitRepository.save(habit);

        return mapToResponse(habit);
    }

    @Transactional
    public void deleteHabit(Long habitId) {
        // Soft delete habit
        HabitEntity habit = getActiveOrPausedHabit(habitId);
        habit.setStatus(HabitStatus.DELETED);
        habitRepository.save(habit);
    }

    /**
     * Helper to load habit and verify it exists and is owned by the current user, and not deleted.
     */
    public HabitEntity getActiveOrPausedHabit(Long habitId) {
        UserEntity user = currentUserProvider.getCurrentUser();
        HabitEntity habit = habitRepository.findByIdAndUser(habitId, user)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, ErrorCode.HABIT_NOT_FOUND, 
                        "Habit not found or access denied"));

        if (habit.getStatus() == HabitStatus.DELETED) {
            throw new AppException(HttpStatus.NOT_FOUND, ErrorCode.HABIT_NOT_FOUND, "Habit has been deleted");
        }

        return habit;
    }

    private HabitResponse mapToResponse(HabitEntity habit) {
        return HabitResponse.builder()
                .id(habit.getId())
                .title(habit.getTitle())
                .description(habit.getDescription())
                .category(habit.getCategory().name())
                .frequencyType(habit.getFrequencyType().name())
                .requiresSelfie(habit.isRequiresSelfie())
                .status(habit.getStatus().name())
                .startDate(habit.getStartDate())
                .build();
    }
}
