package com.pm.authservice;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pm.authservice.model.AppUser;
import com.pm.authservice.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WebAuthnEmailLinkTest {

    @Autowired MockMvc mvc;
    @Autowired AppUserRepository appUserRepository;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void passkeyRegistrationAndLoginLinksByEmail() throws Exception {
        String email = "linktest@example.com";
        String username = "linkuser"; // optional; email is primary for linking

        // 1) Start registration with email
        mvc.perform(post("/api/webauthn/register/options")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\""+username+"\",\"email\":\""+email+"\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.challenge").exists());

        // 2) Finish registration with a fake rawId (stub logic accepts it)
        String rawId = base64Url("cred1".getBytes(StandardCharsets.UTF_8));
        mvc.perform(post("/api/webauthn/register/complete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\""+username+"\",\"email\":\""+email+"\",\"attestationResponse\":{\"rawId\":\""+rawId+"\"}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));

        // Verify AppUser exists with email and has an AuthUser
        Optional<AppUser> userOpt = appUserRepository.findByEmail(email);
        assertThat(userOpt).isPresent();
        AppUser appUser = userOpt.get();
        assertThat(appUser.getAuthUser()).isNotNull();
        Long authUserId = appUser.getAuthUser().getId();
        assertThat(authUserId).isNotNull();

        // 3) Start authentication by email; ensure allowCredentials contains our rawId
        MvcResult opts = mvc.perform(post("/api/webauthn/authenticate/options")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\""+email+"\"}"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode optionsJson = MAPPER.readTree(opts.getResponse().getContentAsString());
        assertThat(optionsJson.get("allowCredentials")).isNotNull();
        boolean found = false;
        for (JsonNode n : optionsJson.get("allowCredentials")) {
            if (rawId.equals(n.get("id").asText())) { found = true; break; }
        }
        assertThat(found).isTrue();

        // 4) Finish authentication; expect token and same userId (auth_user.id)
        MvcResult fin = mvc.perform(post("/api/webauthn/authenticate/complete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\""+email+"\",\"assertionResponse\":{\"rawId\":\""+rawId+"\"}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.userId").value(authUserId))
                .andReturn();

        String body = fin.getResponse().getContentAsString();
        JsonNode res = MAPPER.readTree(body);
        assertThat(res.get("token").asText()).isNotBlank();
    }

    private static String base64Url(byte[] data) {
        return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }
}

