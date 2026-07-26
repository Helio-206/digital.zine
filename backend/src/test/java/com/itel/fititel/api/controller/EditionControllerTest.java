package com.itel.fititel.api.controller;

import com.itel.fititel.api.dto.edition.EditionResponse;
import com.itel.fititel.api.exception.ApiAccessDeniedHandler;
import com.itel.fititel.api.exception.ApiAuthenticationEntryPoint;
import com.itel.fititel.application.service.CustomUserDetailsService;
import com.itel.fititel.application.service.EditionService;
import com.itel.fititel.application.service.JwtService;
import com.itel.fititel.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link EditionController}: public reads, ADMIN-only
 * writes (method security), and DTO validation.
 */
@WebMvcTest(EditionController.class)
@Import({SecurityConfig.class, ApiAuthenticationEntryPoint.class, ApiAccessDeniedHandler.class,
        EditionControllerTest.MethodSecurityConfig.class})
class EditionControllerTest {

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityConfig {
    }

    private static final String VALID_BODY = """
            {"magazineId":1,"theme":"Tema","price":290000,"number":5,"releaseDate":"2026-05-01","free":false}
            """;

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    EditionService editionService;

    @MockitoBean
    JwtService jwtService;

    @MockitoBean
    CustomUserDetailsService customUserDetailsService;

    private EditionResponse sample() {
        return new EditionResponse(10L, "Tema", "Lema", "Desc", 290000L, 0, 5,
                LocalDate.of(2026, 5, 1), false, 1L, "FITITEL", null);
    }

    @Test
    void listIsPublic() throws Exception {
        when(editionService.list(any(), any(), any(), any())).thenReturn(Page.empty());
        mockMvc.perform(get("/api/v1/editions"))
                .andExpect(status().isOk());
    }

    @Test
    void getByIdIsPublic() throws Exception {
        when(editionService.getById(10L)).thenReturn(sample());
        mockMvc.perform(get("/api/v1/editions/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.magazineName").value("FITITEL"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanCreate() throws Exception {
        when(editionService.create(any())).thenReturn(sample());
        mockMvc.perform(post("/api/v1/editions")
                        .contentType("application/json")
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createWithInvalidBodyReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/editions")
                        .contentType("application/json")
                        .content("{\"magazineId\":1,\"price\":290000,\"number\":5,\"releaseDate\":\"2026-05-01\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "LEITOR")
    void readerCannotCreate() throws Exception {
        mockMvc.perform(post("/api/v1/editions")
                        .contentType("application/json")
                        .content(VALID_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousCannotCreate() throws Exception {
        mockMvc.perform(post("/api/v1/editions")
                        .contentType("application/json")
                        .content(VALID_BODY))
                .andExpect(status().isUnauthorized());
    }
}
