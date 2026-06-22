package com.habitproof.checkin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckInResponse {
    private Long id;
    private Long habitId;
    private String imageUrl;
    private String note;
    private LocalDate checkInDate;
    private String verificationStatus;
    private BigDecimal faceMatchScore;
    private String qualityStatus;
    private LocalDateTime createdAt;
}
