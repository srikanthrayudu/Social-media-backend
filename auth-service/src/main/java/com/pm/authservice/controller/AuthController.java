package com.pm.authservice.controller;

import com.pm.authservice.dto.LoginRequest;
import com.pm.authservice.dto.RegisterRequest;
import com.pm.authservice.dto.ForgotPasswordRequest;
import com.pm.authservice.dto.ResetPasswordRequest;
import com.pm.authservice.model.AppUser;
import com.pm.authservice.repository.AppUserRepository;
import com.pm.authservice.security.JwtUtil;
import com.pm.authservice.service.AuthService;
import com.pm.authservice.service.PasswordResetOperations;
import com.pm.authservice.service.EmailVerificationService;
import com.pm.authservice.service.DevAuthConfig;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.security.Principal;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AppUserRepository userRepository;
    private final PasswordResetOperations passwordResetService;
    private final EmailVerificationService emailVerificationService;
    private final DevAuthConfig devAuthConfig;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService authService,
                          AppUserRepository userRepository,
                          PasswordResetOperations passwordResetService,
                          EmailVerificationService emailVerificationService,
                          DevAuthConfig devAuthConfig,
                          JwtUtil jwtUtil) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.passwordResetService = passwordResetService;
        this.emailVerificationService = emailVerificationService;
        this.devAuthConfig = devAuthConfig;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid RegisterRequest req) {
        AppUser u = authService.register(req.username(), req.password(), req.email());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", u.getId(),
                "username", u.getUsername(),
                "email", u.getEmail()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest req) {
        String id = req.identifier() == null ? "" : req.identifier().trim();

        // Developer mode: short-circuit with demo JWT for predefined credentials
        if (devAuthConfig.isEnabled()) {
            boolean idMatches = id.equalsIgnoreCase(devAuthConfig.getUsername())
                    || (!devAuthConfig.getEmail().isBlank() && id.equalsIgnoreCase(devAuthConfig.getEmail()));
            boolean pwdMatches = req.password() != null && req.password().equals(devAuthConfig.getPassword());
            if (idMatches && pwdMatches) {
                Long uid = devAuthConfig.getUserId() > 0 ? devAuthConfig.getUserId() : null;
                String token = devAuthConfig.getStaticToken();
                if (token == null || token.isBlank()) {
                    token = jwtUtil.generateToken(devAuthConfig.getUsername(), uid);
                }
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("token", token);
                if (uid != null) body.put("userId", uid);
                return ResponseEntity.ok(body);
            }
        }

        Optional<AppUser> userOpt = id.contains("@")
                ? userRepository.findByEmail(id).or(() -> userRepository.findByUsername(id))
                : userRepository.findByUsername(id).or(() -> userRepository.findByEmail(id));
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        AppUser user = userOpt.get();
        String token = authService.login(user.getUsername(), req.password());
        Long authUserId = user.getAuthUser() != null ? user.getAuthUser().getId() : null;
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("token", token);
        if (authUserId != null) body.put("userId", authUserId);
        return ResponseEntity.ok(body);
    }

    @GetMapping("/dev-token")
    public ResponseEntity<?> devToken() {
        if (!devAuthConfig.isEnabled()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "dev_mode_disabled"));
        }
        Long uid = devAuthConfig.getUserId() > 0 ? devAuthConfig.getUserId() : null;
        String token = devAuthConfig.getStaticToken();
        if (token == null || token.isBlank()) {
            token = jwtUtil.generateToken(devAuthConfig.getUsername(), uid);
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("token", token);
        if (uid != null) body.put("userId", uid);
        body.put("username", devAuthConfig.getUsername());
        return ResponseEntity.ok(body);
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Principal principal) {
        if (principal == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return userRepository.findByUsername(principal.getName())
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(Map.of(
                        "id", u.getId(),
                        "username", u.getUsername(),
                        "email", u.getEmail()
                )))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody @Valid ForgotPasswordRequest req) {
        // In dev/demo, we log the reset link; in production, send via email service
        passwordResetService.requestReset(req.email(), "");
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody @Valid ResetPasswordRequest req) {
        boolean ok = passwordResetService.resetPassword(req.token(), req.newPassword());
        if (ok) return ResponseEntity.ok(Map.of("status", "ok"));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "invalid_or_expired_token"));
    }

    @GetMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestParam("token") String token) {
        boolean ok = emailVerificationService.verify(token);
        if (ok) {
            // Redirect to a simple landing page with success indicator
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create("/index.html?emailVerified=1"))
                    .build();
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "invalid_or_expired_token"));
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<?> resendVerification(@RequestBody Map<String, String> req) {
        String email = req.get("email");
        emailVerificationService.resendForEmail(email);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
