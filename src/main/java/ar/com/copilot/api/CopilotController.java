package ar.com.copilot.api;

import ar.com.copilot.model.request.CopilotRequest;
import ar.com.copilot.model.request.JobMatchRequest;
import ar.com.copilot.model.response.JobMatchResponse;
import ar.com.copilot.service.CopilotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v2/copilot")
@RequiredArgsConstructor
public class CopilotController {

    private final CopilotService copilotService;

    @PostMapping("/chat")
    public Mono<String> chat(@Valid @RequestBody CopilotRequest request) {
        return copilotService.chat(request)
                .onErrorMap(e -> !(e instanceof ResponseStatusException),
                        e -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Chat request failed", e));
    }

    @PostMapping(value = "/resume/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<String> uploadResume(
            @RequestPart("file") FilePart file,
            @RequestParam("userId") String userId) {
        if (userId == null || userId.isBlank()) {
            return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "userId must not be blank"));
        }
        return copilotService.processResume(file, userId)
                .onErrorMap(e -> !(e instanceof ResponseStatusException),
                        e -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Resume upload failed", e));
    }

    @PostMapping("/jobs/match")
    public Mono<List<JobMatchResponse>> matchJobs(@RequestBody JobMatchRequest request) {
        if (request.getUserId() == null || request.getUserId().isBlank()) {
            return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "userId must not be blank"));
        }
        return copilotService.matchJobs(request)
                .onErrorMap(e -> !(e instanceof ResponseStatusException),
                        e -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Job matching failed", e));
    }
}