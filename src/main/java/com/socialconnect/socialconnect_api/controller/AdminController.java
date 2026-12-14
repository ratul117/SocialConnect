
package com.socialconnect.socialconnect_api.controller;

import com.socialconnect.socialconnect_api.entity.User;
import com.socialconnect.socialconnect_api.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;

    public AdminController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Admin Dashboard
    @GetMapping("/dashboard")
    public Map<String, String> getDashboard() {
        return Map.of(
            "message", "Welcome to Admin Dashboard!",
            "status", "Access granted"
        );
    }

    // Get All Users
    @GetMapping("/users")
    public List<Map<String, Object>> getAllUsers() {

        return userRepository.findAll()
            .stream()
            .map(user -> Map.<String, Object>of(
                "id", user.getId(),
                "username", user.getUsername(),
                "email", user.getEmail(),
                "role", user.getRole(),
                "blocked", user.isBlocked()
            ))
            .toList();
    }

    // Block User
    @PutMapping("/users/{id}/block")
    public ResponseEntity<Map<String, String>> blockUser(
            @PathVariable Long id) {

        User user = userRepository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("User not found!")
            );

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.badRequest().body(
                Map.of("message", "Admin account cannot be blocked!")
            );
        }

        user.setBlocked(true);
        userRepository.save(user);

        return ResponseEntity.ok(
            Map.of("message", "User blocked successfully!")
        );
    }

    // Unblock User
    @PutMapping("/users/{id}/unblock")
    public ResponseEntity<Map<String, String>> unblockUser(
            @PathVariable Long id) {

        User user = userRepository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("User not found!")
            );

        user.setBlocked(false);
        userRepository.save(user);

        return ResponseEntity.ok(
            Map.of("message", "User unblocked successfully!")
        );
    }

    // Delete User
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(
            @PathVariable Long id) {

        User user = userRepository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("User not found!")
            );

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.badRequest().body(
                Map.of("message", "Admin account cannot be deleted!")
            );
        }

        userRepository.delete(user);

        return ResponseEntity.ok(
            Map.of("message", "User deleted successfully!")
        );
    }
}
