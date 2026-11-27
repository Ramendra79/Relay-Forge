package com.relayforge.shared.security;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;

import com.relayforge.shared.exception.GlobalExceptionHandler;

/**
 * Routes Spring Security filter-level failures (401/403) to {@link GlobalExceptionHandler}, so they
 * use the same Problem Details format as errors raised inside controllers.
 *
 * <p>If MVC cannot render the problem (for example the client only accepts {@code text/html}), the
 * handler falls back to a plain status code rather than leaving the response half-written.
 */
@Component
public class ProblemDetailsSecurityHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final HandlerExceptionResolver exceptionResolver;

    public ProblemDetailsSecurityHandler(
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) {
        this.exceptionResolver = exceptionResolver;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException ex)
            throws IOException {
        resolve(request, response, ex, HttpServletResponse.SC_UNAUTHORIZED);
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException ex)
            throws IOException {
        resolve(request, response, ex, HttpServletResponse.SC_FORBIDDEN);
    }

    private void resolve(HttpServletRequest request, HttpServletResponse response, Exception ex, int fallbackStatus)
            throws IOException {
        ModelAndView result = exceptionResolver.resolveException(request, response, null, ex);
        if (result == null && !response.isCommitted()) {
            response.sendError(fallbackStatus);
        }
    }
}
