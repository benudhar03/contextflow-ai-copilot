package ar.com.copilot.model.response;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class CareerResponse extends BaseResponse {
    private String summary;
    private List<String> recommendations;
    private List<String> nextSteps;
}