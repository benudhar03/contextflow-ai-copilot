package ar.com.copilot.model.response;

import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
public class JobMatchResponse {
    private String jobId;
    private String title;
    private double matchScore;
    @Builder.Default
    private List<String> missingSkills = new ArrayList<>();
}