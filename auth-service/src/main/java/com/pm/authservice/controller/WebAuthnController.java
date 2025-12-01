package com.pm.authservice.controller;

import com.pm.authservice.model.AuthUser;
import com.pm.authservice.model.AppUser;
import com.pm.authservice.repository.AppUserRepository;
import com.pm.authservice.security.JwtUtil;
import com.pm.authservice.service.WebAuthnService;
import com.pm.authservice.exception.EmailNotVerifiedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
// Primary internal API base (gateway forwards /api/v1 -> /v1 via StripPrefix=1)
@RequestMapping("/v1/webauthn")
public class WebAuthnController {

    private final WebAuthnService webAuthnService;
    private final JwtUtil jwtUtil;
    private final AppUserRepository userRepository;

    @Value("${auth.email-verification.enforce-login:false}")
    private boolean enforceEmailVerification;

    public WebAuthnController(WebAuthnService webAuthnService, JwtUtil jwtUtil, AppUserRepository userRepository) {
        this.webAuthnService = webAuthnService;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    @PostMapping("/register/options")
    public Map<String, Object> startRegistration(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String email = body.get("email");
        return webAuthnService.startRegistration(username, email);
    }

    @PostMapping("/register/complete")
    public ResponseEntity<?> finishRegistration(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        String email = (String) body.get("email");
        boolean ok = webAuthnService.finishRegistration(username, email, (Map<String, Object>) body.get("attestationResponse"));
        return ok ? ResponseEntity.ok(Map.of("status", "ok")) : ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "invalid"));
    }

    @PostMapping("/authenticate/options")
    public Map<String, Object> startAuth(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String email = body.get("email");
        return webAuthnService.startAuthentication(username, email);
    }

    @PostMapping("/authenticate/complete")
    public ResponseEntity<?> finishAuth(@RequestBody Map<String, Object> body) {
        String username = (String) body.get("username");
        String email = (String) body.get("email");
        AuthUser authUser = webAuthnService.finishAuthentication(username, email, (Map<String, Object>) body.get("assertionResponse"));
        if (authUser != null) {
            AppUser appUser = userRepository.findByAuthUserId(authUser.getId()).orElse(null);
            if (enforceEmailVerification && appUser != null && appUser.getEmail() != null && !appUser.getEmail().isBlank() && !appUser.isEmailVerified()) {
                throw new EmailNotVerifiedException("email_not_verified");
            }
            String resolvedUsername = appUser != null ? appUser.getUsername() : username;
            String token = jwtUtil.generateToken(resolvedUsername, authUser.getId());
            return ResponseEntity.ok(Map.of("token", token, "userId", authUser.getId()));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
