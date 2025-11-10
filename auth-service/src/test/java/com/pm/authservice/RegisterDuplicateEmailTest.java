package com.pm.authservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class RegisterDuplicateEmailTest {

    @Autowired MockMvc mvc;

    @Test
    void registeringWithDuplicateEmailReturnsConflict() throws Exception {
        String email = "dup-email@example.com";

        // First registration succeeds
        mvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"user1\",\"password\":\"pass\",\"email\":\""+email+"\"}"))
                .andExpect(status().isCreated());

        // Second registration with same email should return 409
        mvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"user2\",\"password\":\"pass\",\"email\":\""+email+"\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("user already exists"));
    }
}

