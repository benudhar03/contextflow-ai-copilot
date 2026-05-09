package ar.com.copilot.model.request;

import ar.com.copilot.model.response.BaseResponse;
import lombok.experimental.SuperBuilder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class SkillGapResponse extends BaseResponse {
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private List<String> recommendedSkills;
}