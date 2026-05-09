package ar.com.copilot.model.response;

import com.fasterxml.jackson.annotation.JsonProperty;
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
public class ResumeAnalysisResponse {

    @JsonProperty("overallScore")
    private int overallScore;
    @JsonProperty("readabilityScore")
    private int readabilityScore;

    @JsonProperty("sectionScores")
    private Map<String, Integer> sectionScores;

    @JsonProperty("matchedKeywords")
    @Builder.Default
    private List<String> matchedKeywords = List.of();

    @JsonProperty("missingKeywords")
    @Builder.Default
    private List<String> missingKeywords = List.of();

    @JsonProperty("strengths")
    @Builder.Default
    private List<String> strengths = List.of();

    @JsonProperty("weaknesses")
    @Builder.Default
    private List<String> weaknesses = List.of();

    @JsonProperty("suggestions")
    @Builder.Default
    private List<String> suggestions = List.of();

    @JsonProperty("improvedBullets")
    @Builder.Default
    private List<String> improvedBullets = List.of();

    @JsonProperty("metadata")
    private Map<String, Object> metadata;

}