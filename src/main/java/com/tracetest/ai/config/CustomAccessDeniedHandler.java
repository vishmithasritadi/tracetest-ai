package com.tracetest.ai.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tracetest.ai.exception.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Handles 403 Forbidden scenarios when an authenticated user attempts to access
 * a workspace or API they are not authorized for.
 */
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    public CustomAccessDeniedHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {

        String uri = request.getRequestURI();
        String acceptHeader = request.getHeader("Accept");

        if (uri.startsWith("/api/") || (acceptHeader != null && acceptHeader.contains(MediaType.APPLICATION_JSON_VALUE))) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            ErrorResponse error = new ErrorResponse(
                    HttpStatus.FORBIDDEN.value(),
                    "Forbidden",
                    "Access Denied: You do not have the required role to perform this action.",
                    uri
            );
            response.getWriter().write(objectMapper.writeValueAsString(error));
        } else {
            String message = URLEncoder.encode("Access Denied: You do not have permission to access that workspace.", StandardCharsets.UTF_8);
            response.sendRedirect("/?error=" + message);
        }
    }
}
