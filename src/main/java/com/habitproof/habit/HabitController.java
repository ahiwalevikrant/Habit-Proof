package com.habitproof.habit;

import com.habitproof.common.ApiResponse;
import com.habitproof.habit.dto.CreateHabitRequest;
import com.habitproof.habit.dto.HabitResponse;
import com.habitproof.habit.dto.UpdateHabitRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/habits")
@RequiredArgsConstructor
public class HabitController {

    private final HabitService habitService;

    @PostMapping
    public ApiResponse<HabitResponse> createHabit(@Valid @RequestBody CreateHabitRequest request) {
        HabitResponse response = habitService.createHabit(request);
        return ApiResponse.success("Habit created successfully", response);
    }

    @GetMapping
    public ApiResponse<List<HabitResponse>> listHabits() {
        List<HabitResponse> response = habitService.listHabits();
        return ApiResponse.success(response);
    }

    @GetMapping("/{habitId}")
    public ApiResponse<HabitResponse> getHabitDetail(@PathVariable Long habitId) {
        HabitResponse response = habitService.getHabitDetail(habitId);
        return ApiResponse.success(response);
    }

    @PutMapping("/{habitId}")
    public ApiResponse<HabitResponse> updateHabit(
            @PathVariable Long habitId,
            @Valid @RequestBody UpdateHabitRequest request) {
        HabitResponse response = habitService.updateHabit(habitId, request);
        return ApiResponse.success("Habit updated successfully", response);
    }

    @DeleteMapping("/{habitId}")
    public ApiResponse<Void> deleteHabit(@PathVariable Long habitId) {
        habitService.deleteHabit(habitId);
        return ApiResponse.success("Habit deleted successfully", null);
    }
}
