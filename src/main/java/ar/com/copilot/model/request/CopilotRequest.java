package ar.com.copilot.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CopilotRequest {

    @NotBlank(message = "userId must not be blank")
    private String userId;

    @NotBlank(message = "query must not be blank")
    @Size(min = 3, max = 1000, message = "query must be between 3 and 1000 characters")
    private String query;
}