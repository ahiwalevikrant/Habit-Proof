package com.habitproof.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TodayHabitSummary {
    private Long habitId;
    private String title;
    private boolean completedToday;
    private int currentStreak;
}
