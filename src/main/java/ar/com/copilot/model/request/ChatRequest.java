package ar.com.copilot.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChatRequest {

    @NotBlank(message = "Query must not be blank")
    @Size(min = 1, max = 4000, message = "Query must be between 1 and 4000 characters")
    private String query;
    private String sessionId;
    private String conversationId;
}
