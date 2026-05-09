package ar.com.copilot.model.request;

import lombok.Data;

import java.util.List;

@Data
public class SkillGapRequest extends BaseRequest {
    private String targetRole;
    private List<String> currentSkills;
}