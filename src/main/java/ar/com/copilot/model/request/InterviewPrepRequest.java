package ar.com.copilot.model.request;

import lombok.Data;

@Data
public class InterviewPrepRequest extends BaseRequest {
    private String role;
    private int experienceYears;
}