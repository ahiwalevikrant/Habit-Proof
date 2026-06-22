package com.habitproof.face.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZepIrisSearchResponse {
    private boolean success;
    private List<Match> matches;
    private String message;
    private String error;
    
    // Quality metrics
    private Boolean blurPassed;
    private Boolean spoofPassed;
    private Boolean nsfwPassed;
    private Boolean qualityPassed;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Match {
        private String id;
        private double score;
    }
}
