package com.habitproof.habit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HabitResponse {
    private Long id;
    private String title;
    private String description;
    private String category;
    private String frequencyType;
    private boolean requiresSelfie;
    private String status;
    private LocalDate startDate;
}
