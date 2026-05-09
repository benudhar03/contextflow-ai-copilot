package ar.com.copilot.model.request;

import lombok.Data;

@Data
public class CareerQueryRequest extends BaseRequest {
    private String query;
}