package ar.com.copilot.model.request;

import lombok.Data;

@Data
public class CareerPathRequest extends BaseRequest {
    private String currentRole;
    private String targetRole;
}