package com.habitproof.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private int totalHabits;
    private int completedToday;
    private int pendingToday;
    private int bestStreak;
    private List<TodayHabitSummary> todayHabits;
}
