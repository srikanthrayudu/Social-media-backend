package com.pm.authservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pm.authservice.repository.AppUserRepository;
import com.pm.authservice.security.JwtUtil;
import com.pm.authservice.service.AuthService;
import com.pm.authservice.service.DevAuthConfig;
import com.pm.authservice.service.EmailVerificationService;
import com.pm.authservice.service.PasswordResetOperations;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import({JwtUtil.class, AuthControllerDevModeTest.TestConfig.class})
class AuthControllerDevModeTest {

    @Autowired MockMvc mockMvc;
    @Autowired DevAuthConfig devAuthConfig;

    @TestConfiguration
    static class TestConfig {
        @Bean AuthService authService() { return Mockito.mock(AuthService.class); }
        @Bean AppUserRepository appUserRepository() { return Mockito.mock(AppUserRepository.class); }
        @Bean PasswordResetOperations passwordResetOperations() { return Mockito.mock(PasswordResetOperations.class); }
        @Bean EmailVerificationService emailVerificationService() { return Mockito.mock(EmailVerificationService.class); }
        @Bean DevAuthConfig devAuthConfig() { return Mockito.mock(DevAuthConfig.class); }
    }

    @Test
    @DisplayName("/api/auth/dev-token returns token when dev mode enabled")
    void devToken() throws Exception {
        Mockito.when(devAuthConfig.isEnabled()).thenReturn(true);
        Mockito.when(devAuthConfig.getUsername()).thenReturn("demo");
        Mockito.when(devAuthConfig.getUserId()).thenReturn(42L);
        Mockito.when(devAuthConfig.getStaticToken()).thenReturn("");
        Mockito.when(devAuthConfig.getEmail()).thenReturn("");

        mockMvc.perform(get("/api/auth/dev-token"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.userId").value(42))
                .andExpect(jsonPath("$.username").value("demo"));
    }

    @Test
    @DisplayName("/api/auth/login returns demo token when dev credentials match")
    void devLogin() throws Exception {
        Mockito.when(devAuthConfig.isEnabled()).thenReturn(true);
        Mockito.when(devAuthConfig.getUsername()).thenReturn("demo");
        Mockito.when(devAuthConfig.getPassword()).thenReturn("demo");
        Mockito.when(devAuthConfig.getUserId()).thenReturn(0L);
        Mockito.when(devAuthConfig.getStaticToken()).thenReturn("");
        Mockito.when(devAuthConfig.getEmail()).thenReturn("");

        String body = "{\n  \"identifier\": \"demo\",\n  \"password\": \"demo\"\n}";

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }
}
