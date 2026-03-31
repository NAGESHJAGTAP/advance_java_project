package com.project.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.project.entity.RequestLog;
import com.project.service.LogService;

@RestController
public class AnalyticsController {

    private final LogService logService;

    public AnalyticsController(LogService logService) {
        this.logService = logService;
    }

    @GetMapping("/analytics/summary")
    public Map<String, Object> getSummary() {
        return logService.getUsageSummary();
    }

    @GetMapping("/logs")
    public List<RequestLog> getAllRequests() {
        return logService.getAllLogs();
    }

    @GetMapping("/analytics/users/{userId}")
    public Map<String, Object> getUserAnalytics(@PathVariable String userId) {
        List<RequestLog> logs = logService.getLogsForUser(userId);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("userId", userId);
        response.put("totalRequests", logs.size());
        response.put("blockedRequests", logs.stream().filter(log -> log.getStatus() == 429).count());
        response.put("logs", logs);
        return response;
    }
}
