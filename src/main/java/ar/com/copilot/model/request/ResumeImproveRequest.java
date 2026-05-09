package ar.com.copilot.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResumeImproveRequest {

    @NotBlank
    @Size(min = 10, max = 10000)
    private String resumeText;
    private String targetRole;
    private String experienceLevel;
    private String sessionId;
}