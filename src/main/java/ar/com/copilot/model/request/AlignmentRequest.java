package ar.com.copilot.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AlignmentRequest extends BaseRequest {

    @NotBlank(message = "Resume text must not be blank")
    private String resumeText;

    @NotBlank(message = "Target role must not be blank")
    private String targetRole;

    private String jobDescription;

    private String experienceLevel;
}