package ar.com.copilot.model.response;

import lombok.Data;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

@Data
@SuperBuilder
public class BaseResponse {
    private String requestId;
    private String status;
    private Instant timestamp;
}