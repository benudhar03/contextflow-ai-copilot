package ar.com.copilot.util;

import org.springframework.http.MediaType;

public class OpenAIGptConstants {

    public static final String BOUNDARY_CHARS = ".!?,;:\n";
    public static final int MAX_RESUME_CHARS = 12_000;  // prevent context overflow
    public static final int MIN_RESUME_CHARS = 100;

    public static final long MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5MB
    public static final java.util.Set<String> ALLOWED_CONTENT_TYPES = java.util.Set.of(
            MediaType.APPLICATION_PDF_VALUE,
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            MediaType.TEXT_PLAIN_VALUE
    );
}
