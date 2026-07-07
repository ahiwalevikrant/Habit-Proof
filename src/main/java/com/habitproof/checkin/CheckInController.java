package com.habitproof.checkin;

import com.habitproof.checkin.dto.CheckInResponse;
import com.habitproof.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/habits/{habitId}")
@RequiredArgsConstructor
public class CheckInController {

    private final CheckInService checkInService;

    @PostMapping(value = "/check-ins", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<CheckInResponse> createCheckIn(
            @PathVariable Long habitId,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "note", required = false) String note) {
        CheckInResponse response = checkInService.createCheckIn(habitId, file, note);
        String msg = "Check-in recorded. Status: " + response.getVerificationStatus();
        return ApiResponse.success(msg, response);
    }

    @GetMapping("/check-ins")
    public ApiResponse<List<CheckInResponse>> getCheckIns(@PathVariable Long habitId) {
        List<CheckInResponse> response = checkInService.getCheckInsForHabit(habitId);
        return ApiResponse.success(response);
    }
}
