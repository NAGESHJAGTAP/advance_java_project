package com.project.filter;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.service.AuthService;
import com.project.service.LogService;
import com.project.service.RateLimiterService;
import com.project.service.RateLimiterService.RateLimitDecision;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RateLimiterFilter extends OncePerRequestFilter {

    private final RateLimiterService rateLimiterService;
    private final LogService logService;
    private final AuthService authService;
    private final ObjectMapper objectMapper;

    public RateLimiterFilter(RateLimiterService rateLimiterService, LogService logService,
            AuthService authService, ObjectMapper objectMapper) {
        this.rateLimiterService = rateLimiterService;
        this.logService = logService;
        this.authService = authService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return "OPTIONS".equalsIgnoreCase(request.getMethod()) || request.getRequestURI().startsWith("/error");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String userId = extractUserId(request);
        if (userId != null) {
            request.setAttribute("userId", userId);
        }
        String path = request.getRequestURI();

        RateLimitDecision decision = rateLimiterService.checkRequest(userId, path);
        response.setHeader("X-Rate-Limit-Limit", String.valueOf(decision.getAppliedRule().getLimitCount()));
        response.setHeader("X-Rate-Limit-Remaining", String.valueOf(decision.getRemainingRequests()));

        if (!decision.isAllowed()) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("error", "Rate limit exceeded");
            body.put("message", "Too many requests for this user and endpoint");
            body.put("retryAfterSeconds", decision.getRetryAfterSeconds());
            body.put("path", path);

            logService.logRequest(userId, request.getMethod(), path, HttpStatus.TOO_MANY_REQUESTS.value());

            objectMapper.writeValue(response.getWriter(), body);
            return;
        }

        try {
            filterChain.doFilter(request, response);
            logService.logRequest(userId, request.getMethod(), path, response.getStatus());
        } catch (ServletException | IOException ex) {
            logService.logRequest(userId, request.getMethod(), path, HttpStatus.INTERNAL_SERVER_ERROR.value());
            throw ex;
        }
    }

    private String extractUserId(HttpServletRequest request) {
        String apiKey = request.getHeader("X-API-Key");
        if (apiKey == null || apiKey.isBlank()) {
            return null;
        }
        try {
            return authService.getUserByApiKey(apiKey.trim()).getId();
        } catch (Exception ex) {
            return null;
        }
    }
}
