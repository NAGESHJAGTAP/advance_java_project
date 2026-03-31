package com.project.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.project.dto.AuthRequest;
import com.project.entity.User;
import com.project.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(AuthRequest request) {
        String name = requireText(request.getName(), "Name is required");
        String email = requireText(request.getEmail(), "Email is required");
        String password = requireText(request.getPassword(), "Password is required");

        userRepository.findByEmail(email).ifPresent(existing -> {
            throw new IllegalArgumentException("Email already exists");
        });

        String apiKey = generateApiKey();
        User user = new User(null, name, email, password, apiKey);
        return userRepository.save(user);
    }

    public User authenticate(AuthRequest request) {
        String email = requireText(request.getEmail(), "Email is required");
        String password = requireText(request.getPassword(), "Password is required");

        return userRepository.findByEmail(email)
                .filter(user -> Objects.equals(user.getPassword(), password))
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found with id " + id));
    }

    public User updateUser(String id, AuthRequest request) {
        User existing = getUserById(id);

        if (hasText(request.getName())) {
            existing.setName(request.getName().trim());
        }

        if (hasText(request.getEmail()) && !existing.getEmail().equalsIgnoreCase(request.getEmail())) {
            userRepository.findByEmail(request.getEmail()).ifPresent(user -> {
                throw new IllegalArgumentException("Email already exists");
            });
            existing.setEmail(request.getEmail().trim());
        }

        if (hasText(request.getPassword())) {
            existing.setPassword(request.getPassword().trim());
        }

        return userRepository.save(existing);
    }

    public void deleteUser(String id) {
        if (!userRepository.existsById(id)) {
            throw new NoSuchElementException("User not found with id " + id);
        }
        userRepository.deleteById(id);
    }

    public User getUserByApiKey(String apiKey) {
        return userRepository.findByApiKey(apiKey)
                .orElseThrow(() -> new NoSuchElementException("Invalid API key"));
    }

    private String generateApiKey() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private String requireText(String value, String message) {
        if (!hasText(value)) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
