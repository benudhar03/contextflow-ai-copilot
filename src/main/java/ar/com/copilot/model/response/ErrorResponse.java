package ar.com.copilot.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
 
import java.time.Instant;
import java.util.List;
 
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
 
    private String errorCode;
    private String message;
    private String path;
    private Instant timestamp;
    private List<String> details;
}
 