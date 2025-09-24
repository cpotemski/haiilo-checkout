package com.haiilo.checkout.api.generated;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.context.request.NativeWebRequest;

import java.io.IOException;

/**
 * Utility class used by OpenAPI-generated interfaces for embedding example responses.
 */
public final class ApiUtil {

    private ApiUtil() {
    }

    public static void setExampleResponse(NativeWebRequest req, String contentType, String example) {
        HttpServletResponse servletResponse = req.getNativeResponse(HttpServletResponse.class);
        if (servletResponse == null) {
            return;
        }

        try {
            servletResponse.setContentType(contentType);
            servletResponse.getWriter().print(example);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

