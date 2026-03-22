package com.balarama.app.controller;

import com.balarama.app.dto.request.LoginRequest;
import com.balarama.app.dto.request.SignupRequest;
import com.balarama.app.dto.response.ApiResponse;
import com.balarama.app.dto.response.JwtResponse;
import com.balarama.app.model.Role;
import com.balarama.app.model.User;
import com.balarama.app.repository.RoleRepository;
import com.balarama.app.repository.UserRepository;
import com.balarama.app.security.jwt.JwtUtils;
import com.balarama.app.service.implementation.UserDetailsImpl;
import com.balarama.app.service.OtpService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.balarama.app.dto.request.OtpRequest;
import com.balarama.app.dto.request.OtpValidateRequest;
import com.balarama.app.dto.response.OtpIssuedResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    RoleRepository roleRepository;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired private OtpService otpService;

        @PostMapping("/signin")
    public ResponseEntity<?> signIn(@Valid @RequestBody LoginRequest payload) {
        try {
            Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(payload.getUsername(), payload.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(auth);

            String token = jwtUtils.generateJwtToken(auth);
            UserDetailsImpl principal = (UserDetailsImpl) auth.getPrincipal();

            List<String> roleNames = new ArrayList<>();
            for (GrantedAuthority ga : principal.getAuthorities()) {
                roleNames.add(ga.getAuthority());
            }

            JwtResponse jwt = new JwtResponse(
                token, principal.getId(), principal.getUsername(), principal.getEmail(), roleNames
            );

            return ResponseEntity.ok(ApiResponse.success(jwt));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Invalid credentials", "AUTH_401", null));
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest payload) {
        Set<String> requested = payload.getRoles();
        Set<Role> resolved = new HashSet<>();
        if (requested == null || requested.isEmpty()) {
            resolved.add(
                roleRepository.findByName(Role.ERole.ROLE_BUYER)
                    .orElseThrow(() -> new IllegalStateException("Role missing: BUYER"))
            );
        } else {
            for (String raw : requested) {
                String label = raw == null ? "" : raw.trim().toLowerCase();
                Role.ERole key = switch (label) {
                    case "admin" -> Role.ERole.ROLE_ADMIN;
                    case "seller", "sell" -> Role.ERole.ROLE_SELLER;
                    default -> Role.ERole.ROLE_BUYER;
                };
                resolved.add(
                    roleRepository.findByName(key)
                        .orElseThrow(() -> new IllegalStateException("Role missing: " + key.name()))
                );
            }
        }

        User user = new User();
        user.setUsername(payload.getUsername());
        user.setEmail(payload.getEmail());
        user.setPassword(passwordEncoder.encode(payload.getPassword()));
        user.setFullName(payload.getFullName()); // if present in your DTO/entity
        user.setMobile(payload.getMobile());     // changed from setPhoneNumber(...)
        user.setRoles(resolved);

        userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered"));
    }

    @PostMapping("/otp/request")
    public ResponseEntity<?> requestOtp(@Valid @RequestBody OtpRequest body, HttpServletRequest req) {
        log.info("OTP request for mobile={}", body.getMobile());
        OtpIssuedResponse issued = otpService.requestOtp(body.getMobile(), req.getRemoteAddr(), req.getHeader("User-Agent"));
        return ResponseEntity.ok(ApiResponse.success(issued));
    }

    @PostMapping("/otp/validate")
    public ResponseEntity<?> validateOtp(@Valid @RequestBody OtpValidateRequest body, HttpServletRequest req) {
        JwtResponse jwt = otpService.validateOtp(body.getOtpId(), body.getOtp(), body.getMobile(),
                req.getRemoteAddr(), req.getHeader("User-Agent"));
        return ResponseEntity.ok(ApiResponse.success(jwt));
    }
}