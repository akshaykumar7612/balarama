package com.balarama.app.controller;

import com.balarama.app.dto.request.SignupRequest;
import com.balarama.app.dto.request.UpdateUserRequest;
import com.balarama.app.dto.request.UserDto;
import com.balarama.app.dto.response.ApiResponse;
import com.balarama.app.model.Role;
import com.balarama.app.model.User;
import com.balarama.app.repository.RoleRepository;
import com.balarama.app.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashSet;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        var users = userRepository.findAll().stream().map(this::toDto).toList();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @PostMapping("/user")
    public ResponseEntity<?> create(@Valid @RequestBody SignupRequest body) {
        if (userRepository.existsByUsername(body.getUsername())) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Username already taken", "USER_409", null));
        }
        if (userRepository.existsByEmail(body.getEmail())) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Email already in use", "USER_409", null));
        }

        User user = new User();
        user.setUsername(body.getUsername());
        user.setEmail(body.getEmail());
        user.setPassword(passwordEncoder.encode(body.getPassword()));
        user.setFullName(body.getFullName());
        user.setMobile(body.getMobile());
        user.setRoles(resolveRoles(body.getRoles()));

        User saved = userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(toDto(saved)));
    }

    @PutMapping("/user")
    public ResponseEntity<?> update(@Valid @RequestBody UpdateUserRequest body) {
        return userRepository.findByUsername(body.getUsername())
            .map(existing -> {
                if (body.getEmail() != null) existing.setEmail(body.getEmail());
                if (body.getFullName() != null) existing.setFullName(body.getFullName());
                if (body.getMobile() != null) existing.setMobile(body.getMobile());
                if (body.getPassword() != null && !body.getPassword().isBlank()) {
                    existing.setPassword(passwordEncoder.encode(body.getPassword()));
                }
                if (body.getRoles() != null) existing.setRoles(resolveRoles(body.getRoles()));
                return ResponseEntity.ok(ApiResponse.success(userRepository.save(existing)));
            })
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("User not found", "USER_404", null)));
    }

    @DeleteMapping("/user")
    public ResponseEntity<?> delete(@RequestBody java.util.Map<String, String> body) {
        String username = body.get("username");
        return userRepository.findByUsername(username)
            .map(user -> {
                userRepository.delete(user);
                return ResponseEntity.ok(ApiResponse.success("Deleted"));
            })
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("User not found", "USER_404", null)));
    }

    @GetMapping("/user/exists")
    public ResponseEntity<?> existsByUsername(@RequestParam String username) {
        return ResponseEntity.ok(ApiResponse.success(userRepository.existsByUsername(username)));
    }

    @GetMapping("/user/by-username/{username}")
    public ResponseEntity<?> getByUsername(@PathVariable String username) {
        return userRepository.findByUsername(username)
            .map(user -> ResponseEntity.ok(ApiResponse.success(toDto(user))))
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("User not found", "USER_404", null)));
    }

    private UserDto toDto(User user) {
        Set<String> roles = user.getRoles().stream()
            .map(r -> r.getName().name())
            .collect(java.util.stream.Collectors.toSet());
        return new UserDto(user.getUsername(), user.getEmail(), user.getFullName(), user.getMobile(), roles);
    }

    private Set<Role> resolveRoles(Set<String> requested) {
        Set<Role> roles = new HashSet<>();
        if (requested == null || requested.isEmpty()) {
            roles.add(roleRepository.findByName(Role.ERole.ROLE_BUYER)
                .orElseThrow(() -> new IllegalStateException("Role missing: BUYER")));
        } else {
            for (String raw : requested) {
                Role.ERole key = switch (raw == null ? "" : raw.trim().toLowerCase()) {
                    case "admin" -> Role.ERole.ROLE_ADMIN;
                    case "seller", "sell" -> Role.ERole.ROLE_SELLER;
                    default -> Role.ERole.ROLE_BUYER;
                };
                roles.add(roleRepository.findByName(key)
                    .orElseThrow(() -> new IllegalStateException("Role missing: " + key.name())));
            }
        }
        return roles;
    }
}