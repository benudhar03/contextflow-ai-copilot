package ar.com.copilot.model.response;

import ar.com.copilot.model.enums.EventType;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class StreamEvent {

    private String requestId;
    private EventType type;
    private String content;
    private Map<String, Object> metadata;
    private String errorCode;
    private String errorMessage;

}