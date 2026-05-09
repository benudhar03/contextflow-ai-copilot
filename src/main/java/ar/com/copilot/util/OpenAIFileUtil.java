package ar.com.copilot.util;

import lombok.experimental.UtilityClass;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;

@UtilityClass
public class OpenAIFileUtil {

    public String resolveContentType(FilePart file) {
        var contentType = file.headers().getContentType();
        return contentType != null
                ? contentType.toString()
                : MediaType.APPLICATION_OCTET_STREAM_VALUE;
    }
}