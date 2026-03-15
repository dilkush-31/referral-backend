package com.reffersync.controller;

import com.reffersync.dto.Dto;
import com.reffersync.model.User;
import com.reffersync.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    /**
     * GET /api/admin/users
     * List all registered employees.
     */
    @GetMapping("/users")
    public ResponseEntity<List<Dto.AuthResponse>> getAllUsers() {
        List<Dto.AuthResponse> users = userRepository.findAll().stream()
                .map(u -> Dto.AuthResponse.builder()
                        .id(u.getId())
                        .name(u.getName())
                        .email(u.getEmail())
                        .role(u.getRole().name())
                        .department(u.getDepartment())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    /**
     * PATCH /api/admin/users/{id}/deactivate
     * Deactivate an employee account.
     */
    @PatchMapping("/users/{id}/deactivate")
    public ResponseEntity<Dto.MessageResponse> deactivateUser(@PathVariable String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(false);
        userRepository.save(user);
        return ResponseEntity.ok(Dto.MessageResponse.builder()
                .success(true)
                .message("User " + user.getName() + " has been deactivated.")
                .build());
    }

    /**
     * PATCH /api/admin/users/{id}/activate
     * Reactivate an employee account.
     */
    @PatchMapping("/users/{id}/activate")
    public ResponseEntity<Dto.MessageResponse> activateUser(@PathVariable String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(true);
        userRepository.save(user);
        return ResponseEntity.ok(Dto.MessageResponse.builder()
                .success(true)
                .message("User " + user.getName() + " has been activated.")
                .build());
    }
}
