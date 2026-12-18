package com.agripulse.identity;

import com.agripulse.identity.config.SecurityConfig;
import com.agripulse.identity.controller.AuthController;
import com.agripulse.identity.entity.User;
import com.agripulse.identity.exception.GlobalExceptionHandler;
import com.agripulse.identity.repository.UserRepository;
import com.agripulse.identity.security.JwtAuthenticationFilter;
import com.agripulse.identity.service.AuthService;
import com.agripulse.identity.service.JwtService;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        classes = {
                JwtAuthenticationSecurityTest.TestConfig.class,
                SecurityConfig.class,
                JwtAuthenticationFilter.class,
                JwtService.class,
                AuthService.class,
                AuthController.class,
                GlobalExceptionHandler.class,
                JwtAuthenticationSecurityTest.ProtectedTestController.class
        },
        properties = {
                "app.jwt.secret=dGVzdC1zZWNyZXQta2V5LWZvci1hZ3JpcHVsc2UtaWRlbnRpdHktc2VydmljZS0yNTYtYml0cw==",
                "app.jwt.expiration=86400000",
                "spring.autoconfigure.exclude="
                        + "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,"
                        + "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration,"
                        + "org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration"
        }
)
class JwtAuthenticationSecurityTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private Filter springSecurityFilterChain;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UserRepository userRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(springSecurityFilterChain)
                .build();
    }

    @Test
    void registerRemainsPublicAndReturnsJwt() throws Exception {
        when(userRepository.existsByUsername("farmer1")).thenReturn(false);
        when(userRepository.existsByEmail("farmer1@agripulse.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "farmer1",
                                  "email": "farmer1@agripulse.com",
                                  "password": "Password123!"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.username").value("farmer1"))
                .andExpect(jsonPath("$.role").value("FARM_MANAGER"));
    }

    @Test
    void loginRemainsPublicAndValidatesCredentials() throws Exception {
        User user = new User();
        user.setUsername("farmer1");
        user.setEmail("farmer1@agripulse.com");
        user.setPassword(passwordEncoder.encode("Password123!"));
        user.setRole("FARM_MANAGER");
        user.setEnabled(true);

        when(userRepository.findByUsername("farmer1")).thenReturn(Optional.of(user));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "farmer1",
                                  "password": "Password123!"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.username").value("farmer1"))
                .andExpect(jsonPath("$.role").value("FARM_MANAGER"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "farmer1",
                                  "password": "WrongPassword!"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointRequiresValidJwtAndEnforcesRoles() throws Exception {
        // Missing token -> 401 Unauthorized
        mockMvc.perform(get("/api/test/protected"))
                .andExpect(status().isUnauthorized());

        // Invalid token -> 401 Unauthorized
        mockMvc.perform(get("/api/test/protected")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());

        // Expired token -> 401 Unauthorized
        JwtService expiredJwtService = new JwtService(
                "dGVzdC1zZWNyZXQta2V5LWZvci1hZ3JpcHVsc2UtaWRlbnRpdHktc2VydmljZS0yNTYtYml0cw==",
                -1000L
        );
        String expiredToken = expiredJwtService.generateToken("farmer1", "FARM_MANAGER");
        mockMvc.perform(get("/api/test/protected")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());

        // Valid token with FARM_MANAGER role -> 200 on authenticated & FARM_MANAGER routes, 403 on ADMIN route
        String validToken = jwtService.generateToken("farmer1", "FARM_MANAGER");

        mockMvc.perform(get("/api/test/protected")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/test/manager")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/test/admin")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isForbidden());
    }

    @Configuration
    @EnableAutoConfiguration
    static class TestConfig {
    }

    @RestController
    static class ProtectedTestController {

        @GetMapping("/api/test/protected")
        public String protectedEndpoint() {
            return "ok";
        }

        @PreAuthorize("hasRole('FARM_MANAGER')")
        @GetMapping("/api/test/manager")
        public String managerEndpoint() {
            return "manager";
        }

        @PreAuthorize("hasRole('ADMIN')")
        @GetMapping("/api/test/admin")
        public String adminEndpoint() {
            return "admin";
        }
    }
}
