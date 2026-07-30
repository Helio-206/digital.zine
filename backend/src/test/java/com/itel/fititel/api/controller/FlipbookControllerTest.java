package com.itel.fititel.api.controller;

import com.itel.fititel.api.dto.flipbook.FlipbookPageSummary;
import com.itel.fititel.api.dto.flipbook.FlipbookResponse;
import com.itel.fititel.api.exception.ApiAccessDeniedHandler;
import com.itel.fititel.api.exception.ApiAuthenticationEntryPoint;
import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.application.service.CustomUserDetailsService;
import com.itel.fititel.application.service.FlipbookProcessingService;
import com.itel.fititel.application.service.FlipbookService;
import com.itel.fititel.application.service.JwtService;
import com.itel.fititel.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link FlipbookController}: the GET is public; the upload
 * is ADMIN-only (method security). Collaborators are mocked.
 */
@WebMvcTest(FlipbookController.class)
@Import({SecurityConfig.class, ApiAuthenticationEntryPoint.class, ApiAccessDeniedHandler.class,
        FlipbookControllerTest.MethodSecurityConfig.class})
class FlipbookControllerTest {

    /** Enables @PreAuthorize inside the web slice. */
    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityConfig {
    }

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    FlipbookService flipbookService;

    @MockitoBean
    FlipbookProcessingService flipbookProcessingService;

    @MockitoBean
    JwtService jwtService;

    @MockitoBean
    CustomUserDetailsService customUserDetailsService;

    private MockMultipartFile pdf(byte[] content) {
        return new MockMultipartFile("pdf", "edicao.pdf", "application/pdf", content);
    }

    // --- GET (public) ---

    @Test
    void getFlipbookIsPublicAndReturnsStructure() throws Exception {
        FlipbookResponse response = new FlipbookResponse("PRONTO", LocalDateTime.now(),
                List.of(new FlipbookPageSummary(1, "CAPA")));
        when(flipbookService.getByEdition(eq(7L))).thenReturn(response);

        mockMvc.perform(get("/api/v1/editions/7/flipbook"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.processingState").value("PRONTO"))
                .andExpect(jsonPath("$.pages[0].type").value("CAPA"));
    }

    @Test
    void getFlipbookReturns404WhenAbsent() throws Exception {
        when(flipbookService.getByEdition(eq(99L)))
                .thenThrow(new ResourceNotFoundException("Flipbook", 99L));

        mockMvc.perform(get("/api/v1/editions/99/flipbook"))
                .andExpect(status().isNotFound());
    }

    // --- POST (ADMIN upload) ---

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanUpload() throws Exception {
        when(flipbookProcessingService.startProcessing(eq(7L))).thenReturn(5L);

        mockMvc.perform(multipart("/api/v1/editions/7/flipbook").file(pdf(new byte[]{1, 2, 3})))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.flipbookId").value(5))
                .andExpect(jsonPath("$.processingState").value("PROCESSANDO"));
    }

    @Test
    @WithMockUser(roles = "EDITOR")
    void editorCanUpload() throws Exception {
        when(flipbookProcessingService.startProcessing(eq(7L))).thenReturn(5L);

        mockMvc.perform(multipart("/api/v1/editions/7/flipbook").file(pdf(new byte[]{1, 2, 3})))
                .andExpect(status().isAccepted());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void uploadWithEmptyFileReturns422() throws Exception {
        mockMvc.perform(multipart("/api/v1/editions/7/flipbook").file(pdf(new byte[0])))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @WithMockUser(roles = "LEITOR")
    void readerCannotUpload() throws Exception {
        mockMvc.perform(multipart("/api/v1/editions/7/flipbook").file(pdf(new byte[]{1, 2, 3})))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousCannotUpload() throws Exception {
        mockMvc.perform(multipart("/api/v1/editions/7/flipbook").file(pdf(new byte[]{1, 2, 3})))
                .andExpect(status().isUnauthorized());
    }
}
