package com.habitproof.timeline;

import com.habitproof.common.ApiResponse;
import com.habitproof.timeline.dto.TimelineResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/habits/{habitId}/timeline")
@RequiredArgsConstructor
public class TimelineController {

    private final TimelineService timelineService;

    @GetMapping
    public ApiResponse<TimelineResponse> getHabitTimeline(@PathVariable Long habitId) {
        TimelineResponse response = timelineService.getHabitTimeline(habitId);
        return ApiResponse.success(response);
    }
}
