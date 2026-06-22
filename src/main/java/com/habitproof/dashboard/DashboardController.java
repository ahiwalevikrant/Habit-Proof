package com.habitproof.dashboard;

import com.habitproof.common.ApiResponse;
import com.habitproof.dashboard.dto.DashboardResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ApiResponse<DashboardResponse> getDashboardSummary() {
        DashboardResponse response = dashboardService.getDashboardSummary();
        return ApiResponse.success(response);
    }
}
