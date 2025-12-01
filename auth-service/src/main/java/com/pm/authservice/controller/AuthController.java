package com.pm.authservice.controller;

import com.pm.authservice.dto.LoginRequest;
import com.pm.authservice.dto.RegisterRequest;
import com.pm.authservice.dto.ForgotPasswordRequest;
import com.pm.authservice.dto.ResetPasswordRequest;
import com.pm.authservice.model.AppUser;
import com.pm.authservice.repository.AppUserRepository;
import com.pm.authservice.service.AuthService;
import com.pm.authservice.service.PasswordResetOperations;
import com.pm.authservice.service.EmailVerificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.security.Principal;
import java.util.*;

@RestController
// Primary internal API base (gateway forwards /api/v1 -> /v1 via StripPrefix=1)
@RequestMapping("/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final AppUserRepository userRepository;
    private final PasswordResetOperations passwordResetService;
    private final EmailVerificationService emailVerificationService;

    public AuthController(AuthService authService,
                          AppUserRepository userRepository,
                          PasswordResetOperations passwordResetService,
                          EmailVerificationService emailVerificationService) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.passwordResetService = passwordResetService;
        this.emailVerificationService = emailVerificationService;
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
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest req,
                                    @RequestHeader(value = "User-Agent", required = false) String userAgent,
                                    HttpServletRequest request) {
        String id = req.identifier() == null ? "" : req.identifier().trim();

        Optional<AppUser> userOpt = id.contains("@")
                ? userRepository.findByEmail(id).or(() -> userRepository.findByUsername(id))
                : userRepository.findByUsername(id).or(() -> userRepository.findByEmail(id));
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        AppUser user = userOpt.get();
        String ipAddress = getClientIpAddress(request);
        String token = authService.login(user.getUsername(), req.password(), ipAddress, userAgent);

        Long authUserId = user.getAuthUser() != null ? user.getAuthUser().getId() : null;
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("token", token);
        if (authUserId != null) body.put("userId", authUserId);
        return ResponseEntity.ok(body);
    }

    /**
     * Extracts the real client IP address from the request
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String[] headerNames = {
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR",
            "HTTP_X_FORWARDED",
            "HTTP_X_CLUSTER_CLIENT_IP",
            "HTTP_CLIENT_IP",
            "HTTP_FORWARDED_FOR",
            "HTTP_FORWARDED",
            "HTTP_VIA",
            "REMOTE_ADDR"
        };

        for (String header : headerNames) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                // Handle multiple IPs (take the first one)
                if (ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        }

        return request.getRemoteAddr();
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
