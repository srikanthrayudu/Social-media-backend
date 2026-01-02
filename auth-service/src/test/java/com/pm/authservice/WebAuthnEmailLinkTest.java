package com.pm.authservice;

import com.pm.authservice.repository.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * WebAuthn and Email Link Authentication Tests.
 *
 * Spring Boot 4.x / Spring 7 / Java 25 compliant:
 * - Uses @ServiceConnection for automatic DataSource configuration
 * - Uses @Testcontainers for container lifecycle management
 * - Uses constructor injection (no @Autowired)
 * - Uses WebEnvironment.MOCK to avoid web server overhead
 */
@Tag("integration")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Testcontainers
@ActiveProfiles("test")
@DisplayName("WebAuthn and Email Link Tests")
class WebAuthnEmailLinkTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("authdb")
        .withUsername("test")
        .withPassword("test");

    private MockMvc mvc;
    private final AppUserRepository appUserRepository;
    private final WebApplicationContext webApplicationContext;

    WebAuthnEmailLinkTest(AppUserRepository appUserRepository, WebApplicationContext webApplicationContext) {
        this.appUserRepository = appUserRepository;
        this.webApplicationContext = webApplicationContext;
    }

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders
            .webAppContextSetup(webApplicationContext)
            .apply(springSecurity())
            .build();
        appUserRepository.deleteAll();
    }

    @Nested
    @DisplayName("Registration Flow")
    class RegistrationFlow {

        @Test
        @DisplayName("Should complete registration flow")
        void testRegistrationFlow() throws Exception {
            String json = """
                {"username":"user1","email":"user1@example.com","password":"Pass@123"}
                """;
            mvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("user1"))
                .andExpect(jsonPath("$.email").value("user1@example.com"));
        }

        @Test
        @DisplayName("Should register and login successfully")
        void testRegisterAndLogin() throws Exception {
            // Register
            String registerJson = """
                {"username":"flowuser","email":"flow@example.com","password":"Flow@123"}
                """;
            mvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(registerJson))
                .andExpect(status().isCreated());

            // Login
            String loginJson = """
                {"identifier":"flowuser","password":"Flow@123"}
                """;
            MvcResult result = mvc.perform(post("/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn();

            String response = result.getResponse().getContentAsString();
            assertThat(response).contains("token");
        }
    }

    @Nested
    @DisplayName("Email Verification Flow")
    class EmailVerificationFlow {

        @Test
        @DisplayName("Should accept email verification request")
        void testEmailVerification() throws Exception {
            // Register user
            mvc.perform(post("/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"username":"verifyuser","email":"verify@example.com","password":"Verify@123"}
                        """))
                .andExpect(status().isCreated());

            // Request resend verification
            mvc.perform(post("/v1/auth/resend-verification")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {"email":"verify@example.com"}
                        """))
                .andExpect(status().isOk());
        }
    }
}
