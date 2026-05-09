package ar.com.copilot.model.request;

import lombok.Data;

import java.util.List;

@Data
public class CareerRequest extends BaseRequest {
    private String currentRole;
    private String targetRole;
    private int experienceYears;
    private List<String> skills;
    private String goal;
}