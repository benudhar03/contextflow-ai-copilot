package ar.com.copilot.util;

import lombok.experimental.UtilityClass;

import static ar.com.copilot.util.OpenAIGptConstants.BOUNDARY_CHARS;

@UtilityClass
public class OpenAIStringUtil {

    public String safe(String value) {
        return value == null ? "" : value.trim();
    }

    public String listToString(Object value) {
        return value == null ? "" : value.toString();
    }

    public boolean hasBoundary(String token) {
        if (token == null) return false;

        for (char c : token.toCharArray()) {
            if (BOUNDARY_CHARS.indexOf(c) >= 0) {
                return true;
            }
        }
        return false;
    }
}