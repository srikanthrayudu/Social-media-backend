package com.pm.authservice.controller;

import com.pm.authservice.dto.*;
import com.pm.authservice.model.AuthUser;
import com.pm.authservice.model.AppUser;
import com.pm.authservice.repository.AppUserRepository;
import com.pm.authservice.security.JwtUtil;
import com.pm.authservice.service.WebAuthnService;
import com.pm.authservice.exception.EmailNotVerifiedException;
import com.pm.authservice.config.AuthProperties;
import io.micrometer.observation.annotation.Observed;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth/webauthn")
@Observed(name = "webauthn.controller")
public class WebAuthnController {

    private final WebAuthnService webAuthnService;
    private final JwtUtil jwtUtil;
    private final AppUserRepository userRepository;

    private final AuthProperties authProperties;

    public WebAuthnController(WebAuthnService webAuthnService, JwtUtil jwtUtil, AppUserRepository userRepository,
            AuthProperties authProperties) {
        this.webAuthnService = webAuthnService;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.authProperties = authProperties;
    }

    @PostMapping("/register/options")
    public Map<String, Object> startRegistration(@RequestBody WebAuthnOptionsRequest body) {
        return webAuthnService.startRegistration(body.username(), body.email());
    }

    @PostMapping("/register/complete")
    public ResponseEntity<?> finishRegistration(@RequestBody WebAuthnRegisterCompleteRequest body) {
        boolean ok = webAuthnService.finishRegistration(body.username(), body.email(), body.attestationResponse());
        return ok ? ResponseEntity.ok(StatusResponse.ok())
                : ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse("invalid"));
    }

    @PostMapping("/authenticate/options")
    public Map<String, Object> startAuth(@RequestBody WebAuthnOptionsRequest body) {
        return webAuthnService.startAuthentication(body.username(), body.email());
    }

    @PostMapping("/authenticate/complete")
    public ResponseEntity<?> finishAuth(@RequestBody WebAuthnAuthCompleteRequest body) {
        AuthUser authUser = webAuthnService.finishAuthentication(body.username(), body.email(),
                body.assertionResponse());
        if (authUser != null) {
            AppUser appUser = userRepository.findByAuthUserId(authUser.getId()).orElse(null);
            if (authProperties.emailVerification().enforceLogin() && appUser != null && appUser.getEmail() != null
                    && !appUser.getEmail().isBlank() && !appUser.isEmailVerified()) {
                throw new EmailNotVerifiedException("email_not_verified");
            }
            String resolvedUsername = appUser != null ? appUser.getUsername() : body.username();
            String token = jwtUtil.generateToken(resolvedUsername, authUser.getId());
            return ResponseEntity.ok(new LoginResponse(token, authUser.getId()));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
