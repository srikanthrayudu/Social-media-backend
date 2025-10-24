package com.pm.authservice.service;

import com.pm.authservice.exception.InvalidCredentialsException;
import com.pm.authservice.exception.UserAlreadyExistsException;
import com.pm.authservice.exception.EmailNotVerifiedException;
import com.pm.authservice.model.AppUser;
import com.pm.authservice.model.AuthUser;
import com.pm.authservice.repository.AppUserRepository;
import com.pm.authservice.repository.AuthUserRepository;
import com.pm.authservice.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AppUserRepository userRepo;
    private final AuthUserRepository authUserRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailVerificationService emailVerificationService;

    @Value("${auth.email-verification.enforce-login:false}")
    private boolean enforceEmailVerification;

    public AuthService(AppUserRepository userRepo, AuthUserRepository authUserRepo, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, EmailVerificationService emailVerificationService) {
        this.userRepo = userRepo;
        this.authUserRepo = authUserRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.emailVerificationService = emailVerificationService;
    }

    public AppUser register(String username, String rawPassword, String email) {
        String normEmail = (email == null || email.isBlank()) ? null : email.trim().toLowerCase();
        // Email uniqueness (when provided)
        if (normEmail != null) {
            userRepo.findByEmail(normEmail).ifPresent(u -> { throw new UserAlreadyExistsException("user already exists"); });
        }
        // If username not provided, derive from email; if provided, normalize
        String uname = (username == null || username.isBlank()) ? deriveUsernameFromEmail(normEmail) : username.trim();
        // Ensure username unique (adjust if collision)
        if (userRepo.findByUsername(uname).isPresent()) {
            uname = uniquifyUsername(uname);
        }

        AuthUser au = authUserRepo.save(new AuthUser());
        AppUser u = new AppUser();
        u.setAuthUser(au);
        u.setUsername(uname);
        u.setPasswordHash(rawPassword == null ? null : passwordEncoder.encode(rawPassword));
        u.setEmail(normEmail);
        u.setEnabled(true);
        u = userRepo.save(u);

        if (normEmail != null) {
            emailVerificationService.createAndSend(au, normEmail);
        }
        return u;
    }

    public String login(String username, String password) {
        AppUser user = userRepo.findByUsername(username)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials"));
        if (password == null || password.isBlank()) {
            throw new InvalidCredentialsException("Invalid credentials");
        }
        if (user.getPasswordHash() == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid credentials");
        }
        if (enforceEmailVerification && user.getEmail() != null && !user.getEmail().isBlank() && !user.isEmailVerified()) {
            throw new EmailNotVerifiedException("email_not_verified");
        }
        Long authUserId = user.getAuthUser() != null ? user.getAuthUser().getId() : null;
        return jwtUtil.generateToken(user.getUsername(), authUserId);
    }

    private String deriveUsernameFromEmail(String email) {
        if (email == null) {
            // Fallback: generic base with counter
            return uniquifyUsername("user");
        }
        String base = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
        base = base.replaceAll("[^a-zA-Z0-9._-]", "");
        if (base.isBlank()) base = "user";
        return base;
    }

    private String uniquifyUsername(String base) {
        String b = (base == null || base.isBlank()) ? "user" : base;
        String candidate = b;
        int i = 1;
        while (userRepo.findByUsername(candidate).isPresent()) {
            candidate = b + i;
            i++;
            if (i > 1000) break; // safety
        }
        return candidate;
    }
}
