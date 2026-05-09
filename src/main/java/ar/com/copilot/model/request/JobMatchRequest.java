package ar.com.copilot.model.request;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class JobMatchRequest extends BaseRequest {

    private String resumeText;
    private String jobDescription;
}