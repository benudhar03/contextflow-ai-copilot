package ar.com.copilot.service;


import ar.com.copilot.exception.InvalidFileException;
import ar.com.copilot.model.request.ResumeGenerateRequest;
import ar.com.copilot.model.request.ResumeImproveRequest;
import ar.com.copilot.model.request.ResumeOptimizeRequest;
import ar.com.copilot.model.response.ResumeAnalysisResponse;
import ar.com.copilot.model.response.ResumeOptimizationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.apache.tika.detect.DefaultDetector;
import org.apache.tika.detect.Detector;
import org.apache.tika.io.TikaInputStream;
import org.apache.tika.metadata.Metadata;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.ByteArrayInputStream;
import java.util.Set;

import static ar.com.copilot.util.OpenAIStringUtil.*;


@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ChatClient chatClient;
    private final Tika tika = new Tika();

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain"
    );

    public Mono<ResumeAnalysisResponse> analyze(
            FilePart file, String jobDescription, String targetRole, String requestId) {
        return extractAndValidateFile(file)
                .flatMap(text -> analyzeResumeText(text, jobDescription, targetRole))
                .doOnError(err -> log.error("Resume analysis failed | requestId={} | error={}",
                        requestId, err.getMessage(), err))
                .onErrorMap(e -> !(e instanceof InvalidFileException),  // don't wrap known errors
                        e -> new RuntimeException("Failed to analyze resume", e));
    }

    private Mono<String> extractAndValidateFile(FilePart filePart) {
        return DataBufferUtils.join(filePart.content())
                .map(dataBuffer -> {
                    byte[] bytes = new byte[dataBuffer.readableByteCount()];
                    dataBuffer.read(bytes);
                    DataBufferUtils.release(dataBuffer);
                    return bytes;
                })
                .flatMap(bytes -> {
                    String detectedType = detectContentType(bytes);

                    log.info("Detected content type: {} for file: {}",
                            detectedType, filePart.filename());

                    if (!ALLOWED_CONTENT_TYPES.contains(detectedType)) {
                        return Mono.error(new InvalidFileException(
                                "Unsupported file type: " + detectedType + ". Allowed: PDF, DOCX, TXT",
                                "INVALID_FILE_TYPE"
                        ));
                    }
                    return parseBytesToText(bytes);
                });
    }

    private String detectContentType(byte[] bytes) {
        try {
            Detector detector = new DefaultDetector();
            Metadata metadata = new Metadata();
            TikaInputStream tikaStream = TikaInputStream.get(bytes);
            return detector.detect(tikaStream, metadata).toString();
        } catch (Exception e) {
            log.warn("Content type detection failed, defaulting to octet-stream");
            return MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
    }

    private Mono<String> parseBytesToText(byte[] bytes) {
        try {
            return Mono.just(tika.parseToString(new ByteArrayInputStream(bytes)));
        } catch (Exception e) {
            return Mono.error(new RuntimeException("Resume parsing failed", e));
        }
    }

    private Mono<ResumeAnalysisResponse> analyzeResumeText(
            String resumeText, String jobDescription, String targetRole) {
        String prompt = """
            Analyze the resume against the job description and return JSON with:
            overallScore, sectionScores, missingKeywords, matchedKeywords,
            suggestions, improvedBullets, strengths, weaknesses, readabilityScore

            Target Role: %s

            Job Description:
            %s

            Resume:
            %s
            """.formatted(targetRole, jobDescription, resumeText);
        return Mono.fromCallable(() ->
                        chatClient.prompt()
                                .user(prompt)
                                .call()
                                .entity(ResumeAnalysisResponse.class)
                )
                .subscribeOn(Schedulers.boundedElastic())
                .doOnError(ex -> log.error("AI parsing failed", ex))
                .onErrorResume(ex -> Mono.just(fallbackResponse()));
    }

    private ResumeAnalysisResponse fallbackResponse() {
        return ResumeAnalysisResponse.builder()
                .overallScore(0)
                .suggestions(java.util.List.of("Unable to analyze resume. Please retry."))
                .build();
    }

    public Mono<String> generate(ResumeGenerateRequest request) {
        String prompt = buildGeneratePrompt(request);

        return Mono.fromCallable(() ->
                chatClient.prompt().user(prompt)
                        .call()
                        .content()
                )
                .doOnError(ex -> log.error("Resume generation failed", ex))
                .onErrorResume(ex -> Mono.just("Failed to generate resume. Please retry."));
    }

    private String buildGeneratePrompt(ResumeGenerateRequest request) {

        return """
            You are an expert resume writer.

            Generate a professional, ATS-optimized resume in clean Markdown format.

            Guidelines:
            - Use strong action verbs
            - Include measurable impact (%%, scale, performance)
            - Keep bullet points concise (1–2 lines)
            - Tailor for the target role
            - Ensure ATS-friendly formatting

            Output Format:
            # Name
            Contact Information

            ## Summary
            ...

            ## Skills
            ...

            ## Experience
            ...

            ## Projects
            ...

            ## Education
            ...

            Candidate Details:

            Name: %s
            Email: %s
            Phone: %s
            LinkedIn: %s
            GitHub: %s

            Skills:
            %s

            Experience:
            %s

            Projects:
            %s

            Education:
            %s

            Target Role: %s
            Experience Level: %s

            Generate only the resume. Do not include explanations.
            """
                .formatted(
                        safe(request.getFullName()),
                        safe(request.getEmail()),
                        safe(request.getPhone()),
                        safe(request.getLinkedin()),
                        safe(request.getGithub()),
                        listToString(request.getSkills()),
                        listToString(request.getExperiences()),
                        listToString(request.getProjects()),
                        listToString(request.getEducation()),
                        safe(request.getTargetRole()),
                        safe(request.getExperienceLevel())
                );
    }

    public Mono<String> improve(ResumeImproveRequest request) {
        String prompt = buildImprovePrompt(request);

        return Mono.fromCallable(() ->
                chatClient.prompt().user(prompt)
                        .call()
                        .content()
                )
                .doOnError(ex -> log.error("Resume improvement failed", ex))
                .onErrorResume(ex -> Mono.just("Failed to improve resume. Please retry."));
    }

    private String buildImprovePrompt(ResumeImproveRequest request) {

        return """
            You are an expert resume reviewer.

            Improve the following resume content.

            Guidelines:
            - Rewrite bullet points with strong action verbs
            - Add measurable impact (%%, numbers, scale)
            - Make content concise and professional
            - Remove weak or generic statements
            - Optimize for ATS systems
            - Tailor for the target role

            Output Format:
            Return the improved resume in clean Markdown format.

            Resume:
            %s

            Target Role: %s
            Experience Level: %s

            Return only the improved resume. Do not include explanations.
            """
                .formatted(
                        safe(request.getResumeText()),
                        safe(request.getTargetRole()),
                        safe(request.getExperienceLevel())
                );
    }

    public Mono<ResumeOptimizationResponse> optimize(ResumeOptimizeRequest request) {
        String prompt = buildOptimizePrompt(request);

        return Mono.fromCallable(() ->
                chatClient.prompt().user(prompt)
                        .call()
                        .entity(ResumeOptimizationResponse.class)
                )
                .doOnError(ex -> log.error("Resume optimization failed", ex))
                .onErrorResume(e -> Mono.just(fallbackOptimizationResponse()));
    }

    private String buildOptimizePrompt(ResumeOptimizeRequest request) {

        return """
            You are an ATS optimization engine.

            Compare the resume with the job description and return ONLY valid JSON.

            JSON format:
            {
              "matchScore": number,
              "matchedKeywords": [string],
              "missingKeywords": [string],
              "improvementSuggestions": [string],
              "optimizedBullets": [string],
              "sectionMatchScores": {
                "skills": number,
                "experience": number,
                "education": number
              },
              "metadata": {}
            }

            Rules:
            - matchScore must be between 0-100
            - Identify strong keyword matches
            - Identify missing critical keywords
            - Suggest improvements based on gaps
            - Rewrite 2-3 impactful bullet points

            Resume:
            %s

            Job Description:
            %s

            Return only JSON. Do not include explanations or markdown.
            """
                .formatted(
                        safe(request.getResumeText()),
                        safe(request.getJobDescription())
                );
    }

    private ResumeOptimizationResponse fallbackOptimizationResponse() {
        return ResumeOptimizationResponse.builder()
                .matchScore(0)
                .matchedKeywords(java.util.List.of())
                .missingKeywords(java.util.List.of())
                .improvementSuggestions(java.util.List.of("Unable to analyze resume. Please try again."))
                .optimizedBullets(java.util.List.of())
                .sectionMatchScores(java.util.Map.of())
                .metadata(java.util.Map.of())
                .build();
    }
}
