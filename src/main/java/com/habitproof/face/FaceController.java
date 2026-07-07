package com.habitproof.face;

import com.habitproof.common.ApiResponse;
import com.habitproof.face.dto.FaceStatusResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/face")
@RequiredArgsConstructor
public class FaceController {

    private final FaceService faceService;

    @PostMapping(value = "/enroll", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<FaceStatusResponse> enrollFace(@RequestParam("file") MultipartFile file) {
        FaceStatusResponse response = faceService.enrollFace(file);
        return ApiResponse.success("Face enrolled successfully", response);
    }

    @GetMapping("/status")
    public ApiResponse<FaceStatusResponse> getFaceStatus() {
        FaceStatusResponse response = faceService.getFaceStatus();
        return ApiResponse.success(response);
    }
}
