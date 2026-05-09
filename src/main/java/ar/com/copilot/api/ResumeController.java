package ar.com.copilot.api;

import ar.com.copilot.exception.InvalidFileException;
import ar.com.copilot.model.request.ResumeAnalyzeRequest;
import ar.com.copilot.model.request.ResumeGenerateRequest;
import ar.com.copilot.model.request.ResumeImproveRequest;
import ar.com.copilot.model.response.ResumeOptimizationResponse;
import ar.com.copilot.model.request.ResumeOptimizeRequest;
import ar.com.copilot.model.response.ResumeAnalysisResponse;
import ar.com.copilot.service.ResumeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import static ar.com.copilot.util.OpenAIRequestUtil.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/resume")
@Tag(name = "Resume", description = "AI-powered resume analysis and optimization")
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResumeAnalysisResponse> analyze(
            @RequestPart("file") FilePart file,
            @RequestParam("jobDescription") String jobDescription,
            @RequestParam("targetRole") String targetRole) {

        String requestId = generateIdempotencyKey();

        log.info("Resume analyze request | requestId={} | filename={} | targetRole={}",
                requestId, file.filename(), targetRole);

        return resumeService.analyze(file, jobDescription, targetRole, requestId);
    }

    @PostMapping("/generate")
    public Mono<String> generate(@RequestBody ResumeGenerateRequest request) {
        return resumeService.generate(request);
    }

    @PostMapping("/improve")
    public Mono<String> improve(@RequestBody ResumeImproveRequest request) {
        return resumeService.improve(request);
    }

    @PostMapping("/optimize")
    public Mono<ResumeOptimizationResponse> optimize(@RequestBody ResumeOptimizeRequest request) {
        return resumeService.optimize(request);
    }
}
