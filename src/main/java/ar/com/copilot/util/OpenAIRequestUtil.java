package ar.com.copilot.util;

import lombok.experimental.UtilityClass;

import java.util.UUID;

@UtilityClass
public class OpenAIRequestUtil {

    public String generateIdempotencyKey() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public String resolveSessionId(String sessionId) {
        if (sessionId != null) {
            String trimmed = sessionId.trim();
            if (!trimmed.isEmpty()) {
                return trimmed;
            }
        }
        return UUID.randomUUID().toString().replace("-", "");
    }
}