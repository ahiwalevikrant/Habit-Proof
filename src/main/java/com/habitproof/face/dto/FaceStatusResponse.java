package com.habitproof.face.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FaceStatusResponse {
    private boolean faceEnrolled;
    private String status;
    private LocalDateTime enrolledAt;
}
