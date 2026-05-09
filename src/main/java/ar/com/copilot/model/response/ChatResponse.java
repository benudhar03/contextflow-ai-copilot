package ar.com.copilot.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
 
import java.time.Instant;
 
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatResponse {
 
    private String content;
    private String sessionId;
    private String conversationId;
    private Instant timestamp;
    private String model;
    private Long processingTimeMs;
}
