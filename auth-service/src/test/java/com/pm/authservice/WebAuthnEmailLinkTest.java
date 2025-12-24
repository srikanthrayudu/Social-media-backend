package com.pm.authservice;

import com.pm.authservice.repository.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
// @AutoConfigureMockMvc
class WebAuthnEmailLinkTest {

    private final MockMvc mvc;
    private final AppUserRepository appUserRepository;

    WebAuthnEmailLinkTest(MockMvc mvc, AppUserRepository appUserRepository) {
        this.mvc = mvc;
        this.appUserRepository = appUserRepository;
    }

    @BeforeEach
    void setup() {
        appUserRepository.deleteAll();
    }

    @Test
    void testRegistrationFlow() throws Exception {
        // Basic test to verify context loads and MockMvc works
        String json = "{\"username\":\"user1\",\"email\":\"user1@example.com\",\"password\":\"pass123\"}";
        mvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated());
    }
}
