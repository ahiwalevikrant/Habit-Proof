package com.habitproof.timeline.dto;

import com.habitproof.checkin.dto.CheckInResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimelineResponse {
    private Long habitId;
    private String title;
    private int currentStreak;
    private int longestStreak;
    private List<CheckInResponse> checkIns;
}
