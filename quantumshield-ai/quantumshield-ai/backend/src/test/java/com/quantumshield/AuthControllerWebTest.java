package com.quantumshield;

import com.quantumshield.controller.AuthController;
import com.quantumshield.dto.AuthDtos.AuthResponse;
import com.quantumshield.security.JwtAuthenticationFilter;
import com.quantumshield.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class)
@Import({com.quantumshield.config.SecurityConfig.class})
class AuthControllerWebTest {

    @Autowired MockMvc mvc;
    @MockBean AuthService authService;
    @MockBean JwtAuthenticationFilter jwtFilter; // satisfy SecurityConfig dependency

    @Test
    @WithMockUser
    void loginReturnsToken() throws Exception {
        when(authService.login(any())).thenReturn(
                new AuthResponse("jwt-token", "Bearer", 1800, "admin", Set.of("ROLE_ADMIN")));

        mvc.perform(post("/api/v1/auth/login").with(csrf())
                .contentType("application/json")
                .content("{\"username\":\"admin\",\"password\":\"Admin@12345\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").value("jwt-token"))
            .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }
}
