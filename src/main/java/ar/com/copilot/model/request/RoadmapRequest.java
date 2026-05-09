package ar.com.copilot.model.request;

import lombok.Data;

import java.util.List;

@Data
public class RoadmapRequest extends BaseRequest {
    private String targetRole;
    private int experienceYears;
    private List<String> currentSkills;
}