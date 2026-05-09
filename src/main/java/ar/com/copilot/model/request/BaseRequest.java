package ar.com.copilot.model.request;

import lombok.Data;

@Data
public class BaseRequest {
    private String sessionId;
    private String userId;
}