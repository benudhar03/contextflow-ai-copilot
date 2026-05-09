package ar.com.copilot.service;

import ar.com.copilot.model.request.CopilotRequest;
import ar.com.copilot.model.request.JobMatchRequest;
import ar.com.copilot.model.response.JobMatchResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.core.io.buffer.DataBufferUtils;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CopilotService {

    private final VectorStore vectorStore;
    private final MemoryService memoryService;
    private final ChatClient chatClient;

    private final Tika tika = new Tika();

    private static final int CHUNK_SIZE = 500;
    private static final int CHUNK_OVERLAP = 100;
    private static final int TOP_K_RESUME = 5;
    private static final int TOP_K_JOBS = 5;


    // 1. CHAT (RAG + MEMORY)
    public Mono<String> chat(CopilotRequest request) {

        return memoryService.searchRelevant(request.getUserId(), request.getQuery())
                .flatMap(memoryDocs -> {
                    String memoryContext = memoryDocs.stream()
                            .map(Document::getText)
                            .collect(Collectors.joining("\n"));

                    return getResumeChunks(request.getUserId(), request.getQuery())
                            .flatMap(resumeChunks -> {
                                String resumeContext = String.join("\n", resumeChunks);
                                String systemPrompt = """
                                        You are an AI Career Copilot helping a user with their career.

                                        Resume Context:
                                        %s

                                        Memory Context (past interactions):
                                        %s

                                        Provide a clear, actionable, and personalized response based on the above.
                                        """.formatted(resumeContext, memoryContext);

                                return Mono.fromCallable(() ->
                                                chatClient.prompt()
                                                        .system(systemPrompt)
                                                        .user(request.getQuery())
                                                        .call()
                                                        .content()
                                        )
                                        .subscribeOn(Schedulers.boundedElastic())
                                        .flatMap(response ->
                                                memoryService.saveMemory(request.getUserId(), request.getQuery())
                                                        .thenReturn(response)
                                        );
                            });
                })
                .doOnError(e -> log.error("Chat failed for userId={}: {}", request.getUserId(), e.getMessage()));
    }

    // ----------------------------------------
    // 2. RESUME PROCESSING (FILE → CHUNK → VECTOR DB)
    // ----------------------------------------
    public Mono<String> processResume(FilePart file, String userId) {

        return DataBufferUtils.join(file.content())
                .map(dataBuffer -> {
                    byte[] bytes = new byte[dataBuffer.readableByteCount()];
                    dataBuffer.read(bytes);
                    DataBufferUtils.release(dataBuffer);
                    return bytes;
                })
                .flatMap(bytes -> Mono.fromCallable(() -> {

                    String text = extractText(bytes);
                    List<String> chunks = chunkText(text);

                    List<Document> documents = chunks.stream()
                            .map(chunk -> {
                                Document doc = new Document(chunk);
                                doc.getMetadata().put("userId", userId);
                                doc.getMetadata().put("type", "resume");
                                doc.getMetadata().put("source", file.filename());
                                return doc;
                            })
                            .toList();

                    vectorStore.add(documents);
                    log.info("Resume processed for userId={}, chunks={}", userId, documents.size());
                    return "Resume uploaded and processed successfully";

                }).subscribeOn(Schedulers.boundedElastic()))
                .doOnError(e -> log.error("Resume processing failed for userId={}: {}", userId, e.getMessage()));
    }

    // ----------------------------------------
    // 3. JOB MATCHING (VECTOR SIMILARITY)
    // ----------------------------------------
    public Mono<List<JobMatchResponse>> matchJobs(JobMatchRequest request) {

        return getResumeChunks(request.getUserId(), "career skills experience")
                .flatMap(resumeChunks -> {
                    if (resumeChunks.isEmpty()) {
                        log.warn("No resume found for userId={}", request.getUserId());
                        return Mono.just(Collections.<JobMatchResponse>emptyList());
                    }

                    String resumeText = String.join("\n", resumeChunks);
                    return Mono.fromCallable(() ->
                                    vectorStore.similaritySearch(
                                            SearchRequest.builder()
                                                    .query(resumeText)
                                                    .topK(TOP_K_JOBS)
                                                    .filterExpression("type == 'job'")
                                                    .build()
                                    )
                            )
                            .subscribeOn(Schedulers.boundedElastic())
                            .flatMap(jobs -> {
                                List<JobMatchResponse> responses = jobs.stream()
                                        .map(job -> JobMatchResponse.builder()
                                                .jobId((String) job.getMetadata().getOrDefault("jobId", UUID.randomUUID().toString()))
                                                .title((String) job.getMetadata().getOrDefault("title", "Unknown Role"))
                                                .matchScore(calculateScore(resumeText, job.getText()))
                                                .missingSkills(Objects.requireNonNullElse(
                                                        extractMissingSkills(resumeText, job.getText()),
                                                        Collections.emptyList()))
                                                .build())
                                        .toList();
                                return Mono.just(responses);
                            });
                });
    }

    // ----------------------------------------
    // HELPER METHODS
    // ----------------------------------------

    private String extractText(byte[] bytes) {
        try (InputStream is = new ByteArrayInputStream(bytes)) {
            return tika.parseToString(is);
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract text from file", e);
        }
    }

    private List<String> chunkText(String text) {
        if (text == null || text.isBlank()) return Collections.emptyList();

        int step = CHUNK_SIZE - CHUNK_OVERLAP;
        if (step <= 0) throw new IllegalStateException("CHUNK_OVERLAP must be less than CHUNK_SIZE");

        List<String> chunks = new ArrayList<>();
        for (int i = 0; i < text.length(); i += step) {
            int end = Math.min(i + CHUNK_SIZE, text.length());
            chunks.add(text.substring(i, end));
        }
        return chunks;
    }

    private Mono<List<String>> getResumeChunks(String userId, String query) {
        return Mono.fromCallable(() -> {
            List<Document> docs = vectorStore.similaritySearch(
                    SearchRequest.builder()
                            .query(query)
                            .topK(TOP_K_RESUME)
                            .filterExpression("userId == '" + userId + "' && type == 'resume'")
                            .build()
            );
            return docs.stream()
                    .map(Document::getText)
                    .toList();
        }).subscribeOn(Schedulers.boundedElastic());
    }

    private double calculateScore(String resume, String job) {
        Set<String> resumeTokens = tokenize(resume);
        Set<String> jobTokens = tokenize(job);

        Set<String> intersection = new HashSet<>(resumeTokens);
        intersection.retainAll(jobTokens);

        Set<String> union = new HashSet<>(resumeTokens);
        union.addAll(jobTokens);

        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }

    private List<String> extractMissingSkills(String resume, String jobDesc) {
        Set<String> resumeTokens = tokenize(resume);
        Set<String> jobTokens = tokenize(jobDesc);

        return jobTokens.stream()
                .filter(token -> !resumeTokens.contains(token))
                .filter(token -> token.length() > 4)
                .sorted()
                .limit(10)
                .collect(Collectors.toList());
    }

    private Set<String> tokenize(String text) {
        if (text == null || text.isBlank()) return Collections.emptySet();
        return Arrays.stream(text.toLowerCase().split("[^a-zA-Z0-9]+"))
                .filter(t -> !t.isBlank())
                .collect(Collectors.toSet());
    }
}