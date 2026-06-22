package com.habitproof.face.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZepIrisInsertResponse {
    private boolean success;
    private String faceId;
    private String message;
    private String error;
    
    // Quality metrics if ZepIris returns them
    private Double blurScore;
    private Double spoofScore;
    private Double nsfwScore;
    private Boolean qualityPassed;
}
