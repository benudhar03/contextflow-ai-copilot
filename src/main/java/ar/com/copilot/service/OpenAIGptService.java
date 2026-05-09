package ar.com.copilot.service;

import ar.com.copilot.exception.AiServiceException;
import ar.com.copilot.model.response.ChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;
import static ar.com.copilot.util.OpenAIStringUtil.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpenAIGptService {

    private final ChatClient chatClient;

    public Flux<String> streamChat(String query, String sessionId) {
        log.info("Streaming chat request | sessionId={} | queryLength={}", sessionId, query.length());

        AtomicReference<StringBuilder> bufferRef =
                new AtomicReference<>(new StringBuilder());

        return chatClient.prompt()
                .user(query)
                .stream().content()
                .mapNotNull(token ->{
                    bufferRef.get().append(token);

                    if (hasBoundary(token)){
                        String chunks =
                                bufferRef.getAndSet(new StringBuilder()).toString().trim();
                        return chunks.isEmpty() ? null : chunks;
                    }
                    return null;
                })
                .concatWith(Mono.defer(()->{
                    String remaining = bufferRef.get().toString().trim();
                    return remaining.isEmpty()
                            ? Mono.empty()
                            : Mono.just(remaining);
                }))
                .doOnComplete(() ->
                        log.info("Stream completed | sessionId={}", sessionId))
                .doOnError(err ->
                        log.error("Stream error | sessionId={} | error={}", sessionId, err.getMessage(), err))
                .onErrorMap(ex ->
                        new AiServiceException("AI streaming failed" + ex.getMessage(), "AI_STREAM_ERROR", ex
                ));
    }

    public Mono<ChatResponse> chat(String query, String sessionId) {
        log.info("Blocking chat request | sessionId={} | queryLength={}", sessionId, query.length());

        long startTime = System.currentTimeMillis();

        return chatClient.prompt()
                .user(query)
                .stream()
                .chatResponse()
                .collectList()
                .map(responses -> {
                    // Assemble full content from all streamed chunks
                    String fullContent = responses.stream()
                            .map(r -> {
                                var result = r.getResult();
                                if (result == null) return "";
                                var output = result.getOutput();
                                if (output == null) return "";
                                String text = output.getText();
                                return text != null ? text : "";
                            })
                            .reduce("", String::concat);

                    // Extract model metadata from last response if available
                    String model = responses.stream()
                            .filter(r -> r.getMetadata() != null)
                            .map(r -> r.getMetadata().getModel())
                            .filter(m -> m != null && !m.isBlank())
                            .findFirst()
                            .orElse("unknown");

                    long elapsed = System.currentTimeMillis() - startTime;
                    log.info("Chat completed | sessionId={} | model={} | tokens={} | durationMs={}",
                            sessionId, model, fullContent.length(), elapsed);

                    return ChatResponse.builder()
                            .content(fullContent)
                            .sessionId(sessionId)
                            .timestamp(Instant.now())
                            .model(model)
                            .processingTimeMs(elapsed)
                            .build();
                })
                .doOnError(err ->
                        log.error("Chat error | sessionId={} | error={}", sessionId, err.getMessage(), err))
                .onErrorMap(ex -> new AiServiceException(
                        "AI chat failed: " + ex.getMessage(),
                        "AI_CHAT_ERROR",
                        ex
                ));
    }

}
