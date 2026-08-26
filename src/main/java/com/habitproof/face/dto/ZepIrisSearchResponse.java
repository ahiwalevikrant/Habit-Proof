package com.habitproof.face.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ZepIrisSearchResponse {
    private boolean success;
    private List<Match> matches;
    
    @JsonProperty("searchResult")
    private SearchResult searchResult;
    
    private String message;
    private String error;
    
    // Quality metrics
    private Boolean blurPassed;
    private Boolean spoofPassed;
    private Boolean nsfwPassed;
    private Boolean qualityPassed;

    public List<Match> getMatches() {
        if (matches != null) {
            return matches;
        }
        if (searchResult != null && searchResult.getMatches() != null) {
            return searchResult.getMatches();
        }
        return Collections.emptyList();
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SearchResult {
        private List<Match> matches;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Match {
        private String id;
        private double score;
    }
}
