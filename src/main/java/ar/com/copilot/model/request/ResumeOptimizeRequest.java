package ar.com.copilot.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResumeOptimizeRequest {

    @NotBlank
    @Size(min = 10, max = 10000)
    private String resumeText;

    @NotBlank
    @Size(min = 10, max = 10000)
    private String jobDescription;
    private String targetRole;
    private String experienceLevel;
    private String sessionId;
}