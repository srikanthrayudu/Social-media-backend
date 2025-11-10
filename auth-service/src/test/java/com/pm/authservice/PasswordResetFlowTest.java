package com.pm.authservice;

import com.pm.authservice.model.AppUser;
import com.pm.authservice.model.PasswordResetToken;
import com.pm.authservice.repository.AppUserRepository;
import com.pm.authservice.repository.PasswordResetTokenRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PasswordResetFlowTest {

    @Autowired MockMvc mvc;
    @Autowired AppUserRepository users;
    @Autowired PasswordResetTokenRepository tokens;

    @Test
    void forgotAndResetPasswordHappyPathAndEdgeCases() throws Exception {
        String username = "reset_user";
        String email = "reset@example.com";
        String oldPwd = "OldPassw0rd!";
        String newPwd = "NewStrongP@ss1";

        // Register
        mvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\""+username+"\",\"email\":\""+email+"\",\"password\":\""+oldPwd+"\"}"))
            .andExpect(status().isCreated());

        Optional<AppUser> uOpt = users.findByEmail(email);
        assertThat(uOpt).isPresent();
        AppUser u = uOpt.get();

        // Request forgot password (should be 200 even if email doesn't exist)
        mvc.perform(post("/api/auth/forgot-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\""+email+"\"}"))
            .andExpect(status().isOk());

        // Find latest token for user
        List<PasswordResetToken> list = tokens.findByUserOrderByCreatedAtDesc(u);
        assertThat(list).isNotEmpty();
        PasswordResetToken prt = list.get(0);
        String token = prt.getToken();
        assertThat(token).isNotBlank();

        // Reset password with token
        mvc.perform(post("/api/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\""+token+"\",\"newPassword\":\""+newPwd+"\"}"))
            .andExpect(status().isOk());

        // Old token cannot be reused
        mvc.perform(post("/api/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\""+token+"\",\"newPassword\":\"Whatever1!\"}"))
            .andExpect(status().isBadRequest());

        // Login with old password should fail
        mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\""+username+"\",\"password\":\""+oldPwd+"\"}"))
            .andExpect(status().isUnauthorized());

        // Login with new password should succeed
        mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\""+username+"\",\"password\":\""+newPwd+"\"}"))
            .andExpect(status().isOk());

        // Invalid token returns 400
        mvc.perform(post("/api/auth/reset-password")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"token\":\"not-a-token\",\"newPassword\":\"XyZ123!aa\"}"))
            .andExpect(status().isBadRequest());
    }
}

