package ar.com.copilot.api;

import ar.com.copilot.model.request.ChatRequest;
import ar.com.copilot.model.response.ChatResponse;
import ar.com.copilot.service.OpenAIGptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static ar.com.copilot.util.OpenAIRequestUtil.*;

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/ai")
@Tag(name = "AI Chat", description = "Endpoints for AI-powered conversational interactions")
public class OpenAIGptController {

    private final OpenAIGptService chatService;

    @Operation(
            summary = "Streaming AI Chat (SSE)",
            description = "Streams AI response token-by-token using Server-Sent Events (SSE) via WebFlux. " +
                    "Each event contains a partial token. Client should concatenate tokens to build the full response."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token stream started successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request payload",
                    content = @Content(schema = @Schema(implementation = ar.com.copilot.model.response.ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "AI service unavailable",
                    content = @Content(schema = @Schema(implementation = ar.com.copilot.model.response.ErrorResponse.class)))
    })
    @ResponseStatus(HttpStatus.OK)
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChat(@Valid @RequestBody ChatRequest request) {
        String sessionId = resolveSessionId(request.getSessionId());
        log.info("SSE stream request | sessionId={}", sessionId);
        return chatService.streamChat(request.getQuery(), sessionId);
    }


    @Operation(
            summary = "Blocking AI Chat (Full Response)",
            description = "Waits for the complete AI response and returns it as a structured JSON object " +
                    "with metadata including model name, session ID, and processing time."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "AI response returned successfully",
                    content = @Content(schema = @Schema(implementation = ChatResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request payload",
                    content = @Content(schema = @Schema(implementation = ar.com.copilot.model.response.ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "AI service unavailable",
                    content = @Content(schema = @Schema(implementation = ar.com.copilot.model.response.ErrorResponse.class)))
    })
    @ResponseStatus(HttpStatus.OK)
    @PostMapping(value = "/chat", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        String sessionId = resolveSessionId(request.getSessionId());
        log.info("Blocking chat request | sessionId={}", sessionId);
        return chatService.chat(request.getQuery(), sessionId);
    }
}
