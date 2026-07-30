package com.itel.fititel.api.controller;

import com.itel.fititel.api.dto.flipbook.FlipbookPageSummary;
import com.itel.fititel.api.exception.ApiAccessDeniedHandler;
import com.itel.fititel.api.exception.ApiAuthenticationEntryPoint;
import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.application.service.CustomUserDetailsService;
import com.itel.fititel.application.service.FlipbookService;
import com.itel.fititel.application.service.JwtService;
import com.itel.fititel.application.service.StorageService;
import com.itel.fititel.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link FlipbookPageController}: the image GET is public
 * (gating happens in the service), the type PATCH is ADMIN-only.
 */
@WebMvcTest(FlipbookPageController.class)
@Import({SecurityConfig.class, ApiAuthenticationEntryPoint.class, ApiAccessDeniedHandler.class,
        FlipbookPageControllerTest.MethodSecurityConfig.class})
class FlipbookPageControllerTest {

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityConfig {
    }

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    FlipbookService flipbookService;

    @MockitoBean
    StorageService storageService;

    @MockitoBean
    JwtService jwtService;

    @MockitoBean
    CustomUserDetailsService customUserDetailsService;

    @Test
    void imageIsServedWithWebpContentType() throws Exception {
        byte[] bytes = new byte[]{'R', 'I', 'F', 'F'};
        when(flipbookService.resolveImageKey(eq(7L), eq(1), any())).thenReturn("edicoes/7/pagina-001.webp");
        when(storageService.read("edicoes/7/pagina-001.webp")).thenReturn(bytes);

        mockMvc.perform(get("/api/v1/editions/7/pages/1/image"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/webp"))
                .andExpect(content().bytes(bytes));
    }

    @Test
    void imageReturns404WhenPageMissing() throws Exception {
        when(flipbookService.resolveImageKey(eq(7L), eq(99), any()))
                .thenThrow(new ResourceNotFoundException("Página", 99));

        mockMvc.perform(get("/api/v1/editions/7/pages/99/image"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanUpdatePageType() throws Exception {
        when(flipbookService.updatePageType(eq(7L), eq(1), any()))
                .thenReturn(new FlipbookPageSummary(1, "CAPA"));

        mockMvc.perform(patch("/api/v1/editions/7/pages/1")
                        .contentType("application/json")
                        .content("{\"type\":\"CAPA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("CAPA"));
    }

    @Test
    @WithMockUser(roles = "EDITOR")
    void editorCanUpdatePageType() throws Exception {
        when(flipbookService.updatePageType(eq(7L), eq(1), any()))
                .thenReturn(new FlipbookPageSummary(1, "CAPA"));

        mockMvc.perform(patch("/api/v1/editions/7/pages/1")
                        .contentType("application/json")
                        .content("{\"type\":\"CAPA\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "LEITOR")
    void readerCannotUpdatePageType() throws Exception {
        mockMvc.perform(patch("/api/v1/editions/7/pages/1")
                        .contentType("application/json")
                        .content("{\"type\":\"CAPA\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousCannotUpdatePageType() throws Exception {
        mockMvc.perform(patch("/api/v1/editions/7/pages/1")
                        .contentType("application/json")
                        .content("{\"type\":\"CAPA\"}"))
                .andExpect(status().isUnauthorized());
    }
}
