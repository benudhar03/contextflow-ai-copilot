package ar.com.copilot.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeOptimizationResponse {

    private int matchScore;
    private List<String> matchedKeywords;
    private List<String> missingKeywords;
    private List<String> improvementSuggestions;
    private List<String> optimizedBullets;
    private Map<String, Integer> sectionMatchScores;
    private Map<String, Object> metadata;
}