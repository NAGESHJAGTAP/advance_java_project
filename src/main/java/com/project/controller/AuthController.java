package com.project.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.project.dto.AuthRequest;
import com.project.entity.User;
import com.project.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/register")
    public ResponseEntity<User> register(@RequestBody AuthRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/auth/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody AuthRequest request) {
        User user = authService.authenticate(request);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Login successful");
        body.put("user", user);
        return ResponseEntity.ok(body);
    }

    @GetMapping("/user/api-key")
    public ResponseEntity<Map<String, String>> getApiKey(HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        User user = authService.getUserById(userId);
        Map<String, String> body = new LinkedHashMap<>();
        body.put("apiKey", user.getApiKey());
        return ResponseEntity.ok(body);
    }

    @GetMapping("/auth/users")
    public List<User> getAllUsers() {
        return authService.getAllUsers();
    }

    @GetMapping("/auth/users/{id}")
    public User getUserById(@PathVariable String id) {
        return authService.getUserById(id);
    }

    @PutMapping("/auth/users/{id}")
    public User updateUser(@PathVariable String id, @RequestBody AuthRequest request) {
        return authService.updateUser(id, request);
    }

    @DeleteMapping("/auth/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        authService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
