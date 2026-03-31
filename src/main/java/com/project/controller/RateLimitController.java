package com.project.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.project.dto.RateLimitDTO;
import com.project.entity.RateLimitRule;
import com.project.service.RateLimiterService;

@RestController
@RequestMapping("/rate-limit")
public class RateLimitController {

    private final RateLimiterService rateLimiterService;

    public RateLimitController(RateLimiterService rateLimiterService) {
        this.rateLimiterService = rateLimiterService;
    }

    @GetMapping
    public List<RateLimitRule> getAllRules() {
        return rateLimiterService.getAllRules();
    }

    @GetMapping("/resolve/{userId}")
    public RateLimitRule resolveRule(@PathVariable String userId,
            @RequestParam(defaultValue = "/**") String path) {
        return rateLimiterService.resolveRule(userId, path);
    }

    @GetMapping("/{id}")
    public RateLimitRule getRuleById(@PathVariable String id) {
        return rateLimiterService.getRuleById(id);
    }

    @PostMapping
    public ResponseEntity<RateLimitRule> createRule(@RequestBody RateLimitDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rateLimiterService.createRule(request));
    }

    @PutMapping("/{id}")
    public RateLimitRule updateRule(@PathVariable String id, @RequestBody RateLimitDTO request) {
        return rateLimiterService.updateRule(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable String id) {
        rateLimiterService.deleteRule(id);
        return ResponseEntity.noContent().build();
    }
}
