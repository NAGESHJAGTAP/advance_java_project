package com.project.service;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.project.entity.RequestLog;
import com.project.repository.RequestLogRepository;

@Service
public class LogService {

    private final RequestLogRepository requestLogRepository;

    public LogService(RequestLogRepository requestLogRepository) {
        this.requestLogRepository = requestLogRepository;
    }

    public RequestLog logRequest(String userId, String method, String endpoint, int status) {
        RequestLog requestLog = new RequestLog();
        requestLog.setUserId(userId);
        requestLog.setMethod(method);
        requestLog.setEndpoint(endpoint);
        requestLog.setStatus(status);
        requestLog.setTimestamp(Instant.now());
        return requestLogRepository.save(requestLog);
    }

    public List<RequestLog> getAllLogs() {
        return requestLogRepository.findAll();
    }

    public List<RequestLog> getLogsForUser(String userId) {
        return requestLogRepository.findByUserId(userId);
    }

    public Map<String, Object> getUsageSummary() {
        List<RequestLog> logs = requestLogRepository.findAll();

        long totalRequests = logs.size();
        long blockedRequests = logs.stream().filter(log -> log.getStatus() >= 400).count();
        long allowedRequests = totalRequests - blockedRequests;

        Map<String, Long> topEndpoints = logs.stream()
                .collect(Collectors.groupingBy(RequestLog::getEndpoint, LinkedHashMap::new, Collectors.counting()));

        Map<String, Long> requestsByUser = logs.stream()
                .collect(Collectors.groupingBy(log -> log.getUserId() == null ? "anonymous" : log.getUserId(),
                        LinkedHashMap::new, Collectors.counting()));

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalRequests", totalRequests);
        summary.put("allowedRequests", allowedRequests);
        summary.put("blockedRequests", blockedRequests);
        summary.put("uniqueUsers", logs.stream().map(RequestLog::getUserId)
                .filter(id -> id != null && !id.isBlank()).distinct().count());
        summary.put("topEndpoints", topEndpoints);
        summary.put("requestsByUser", requestsByUser);
        summary.put("recentRequests", logs.stream().limit(10).toList());
        return summary;
    }
}
