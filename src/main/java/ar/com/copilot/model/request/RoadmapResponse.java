package ar.com.copilot.model.request;

import ar.com.copilot.model.response.BaseResponse;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class RoadmapResponse extends BaseResponse {
    private List<Phase> phases;

    @Data
    public static class Phase {
        private String title;
        private List<String> topics;
        private List<String> resources;
    }
}