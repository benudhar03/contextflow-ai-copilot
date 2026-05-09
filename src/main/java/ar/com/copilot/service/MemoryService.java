package ar.com.copilot.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemoryService {

    private final VectorStore vectorStore;

    public Mono<Void> saveMemory(String userId, String content) {
        return Mono.fromCallable(() -> {                        // ✅ non-blocking
                    Document doc = new Document(content);
                    doc.getMetadata().put("userId", userId);
                    doc.getMetadata().put("type", "memory");
                    vectorStore.add(List.of(doc));
                    log.info("Memory saved for userId={}", userId);
                    return null;
                })
                .subscribeOn(Schedulers.boundedElastic())              // ✅ offload to blocking thread
                .then();                                               // ✅ Mono<null> → Mono<Void>
    }



    public Mono<List<Document>> searchRelevant(String userId, String query) {
        FilterExpressionBuilder b = new FilterExpressionBuilder();
        var filter = b.and(
                b.eq("userId", userId),
                b.eq("type", "memory")
        ).build();
        return Mono.fromCallable(() ->
                        vectorStore.similaritySearch(
                                SearchRequest.builder()
                                        .query(query)
                                        .topK(3)
                                        .filterExpression(filter)
                                        .build()
                        )
                )
                .subscribeOn(Schedulers.boundedElastic())
                .doOnError(e -> log.error(
                        "Memory search failed for userId={}: {}", userId, e.getMessage()));
    }
}