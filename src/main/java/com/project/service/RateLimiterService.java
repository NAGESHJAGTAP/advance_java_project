package com.project.service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.project.dto.RateLimitDTO;
import com.project.entity.RateLimitRule;
import com.project.repository.RateLimitRepository;
import com.project.repository.RequestLogRepository;

@Service
public class RateLimiterService {

    private final RateLimitRepository rateLimitRepository;
    private final RequestLogRepository requestLogRepository;

    public RateLimiterService(RateLimitRepository rateLimitRepository, RequestLogRepository requestLogRepository) {
        this.rateLimitRepository = rateLimitRepository;
        this.requestLogRepository = requestLogRepository;
    }

    public List<RateLimitRule> getAllRules() {
        return rateLimitRepository.findAll();
    }

    public RateLimitRule getRuleById(String id) {
        return rateLimitRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Rate limit rule not found with id " + id));
    }

    public RateLimitRule createRule(RateLimitDTO dto) {
        validateDto(dto);
        RateLimitRule rule = new RateLimitRule();
        rule.setUserId(dto.getUserId());
        rule.setEndpoint(normalizeEndpoint(dto.getEndpoint()));
        rule.setLimitCount(dto.getLimitCount());
        rule.setTimeWindow(dto.getTimeWindow());
        return rateLimitRepository.save(rule);
    }

    public RateLimitRule updateRule(String id, RateLimitDTO dto) {
        validateDto(dto);
        RateLimitRule existing = getRuleById(id);
        existing.setUserId(dto.getUserId());
        existing.setEndpoint(normalizeEndpoint(dto.getEndpoint()));
        existing.setLimitCount(dto.getLimitCount());
        existing.setTimeWindow(dto.getTimeWindow());
        return rateLimitRepository.save(existing);
    }

    public void deleteRule(String id) {
        getRuleById(id);
        rateLimitRepository.deleteById(id);
    }

    public RateLimitRule resolveRule(String userId, String endpoint) {
        return rateLimitRepository.findByUserId(userId).stream()
                .filter(rule -> matches(rule.getEndpoint(), endpoint))
                .findFirst()
                .orElseGet(this::getDefaultRule);
    }

    public RateLimitDecision checkRequest(String userId, String endpoint) {
        RateLimitRule rule = resolveRule(userId, endpoint);
        Instant windowStart = Instant.now().minusSeconds(rule.getTimeWindow());

        long requestCount = requestLogRepository.findByTimestampAfter(windowStart).stream()
                .filter(log -> Objects.equals(log.getUserId(), userId))
                .filter(log -> matches(rule.getEndpoint(), log.getEndpoint()))
                .count();

        boolean allowed = requestCount < rule.getLimitCount();
        return new RateLimitDecision(allowed, (int) Math.max(0, rule.getLimitCount() - requestCount - (allowed ? 1 : 0)),
                allowed ? 0 : rule.getTimeWindow(), rule);
    }

    private void validateDto(RateLimitDTO dto) {
        if (dto.getLimitCount() == null || dto.getLimitCount() < 1) {
            throw new IllegalArgumentException("limitCount must be greater than 0");
        }
        if (dto.getTimeWindow() == null || dto.getTimeWindow() < 1) {
            throw new IllegalArgumentException("timeWindow must be greater than 0");
        }
    }

    private RateLimitRule getDefaultRule() {
        RateLimitRule defaultRule = new RateLimitRule();
        defaultRule.setUserId(null);
        defaultRule.setEndpoint("/**");
        defaultRule.setLimitCount(60);
        defaultRule.setTimeWindow(60);
        return defaultRule;
    }

    private boolean matches(String ruleEndpoint, String requestEndpoint) {
        if (ruleEndpoint == null || ruleEndpoint.equals("/**")) {
            return true;
        }
        if (ruleEndpoint.endsWith("/**")) {
            String prefix = ruleEndpoint.substring(0, ruleEndpoint.length() - 3);
            return requestEndpoint.startsWith(prefix);
        }
        return ruleEndpoint.equals(requestEndpoint);
    }

    private String normalizeEndpoint(String endpoint) {
        return (endpoint == null || endpoint.isBlank()) ? "/**" : endpoint.trim();
    }

    public static class RateLimitDecision {

        private final boolean allowed;
        private final int remainingRequests;
        private final long retryAfterSeconds;
        private final RateLimitRule appliedRule;

        public RateLimitDecision(boolean allowed, int remainingRequests, long retryAfterSeconds,
                RateLimitRule appliedRule) {
            this.allowed = allowed;
            this.remainingRequests = remainingRequests;
            this.retryAfterSeconds = retryAfterSeconds;
            this.appliedRule = appliedRule;
        }

        public boolean isAllowed() {
            return allowed;
        }

        public int getRemainingRequests() {
            return remainingRequests;
        }

        public long getRetryAfterSeconds() {
            return retryAfterSeconds;
        }

        public RateLimitRule getAppliedRule() {
            return appliedRule;
        }
    }
}
