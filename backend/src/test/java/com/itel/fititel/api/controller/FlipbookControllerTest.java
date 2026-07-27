package com.itel.fititel.api.controller;

import com.itel.fititel.api.dto.flipbook.FlipbookPageSummary;
import com.itel.fititel.api.dto.flipbook.FlipbookResponse;
import com.itel.fititel.api.exception.ApiAccessDeniedHandler;
import com.itel.fititel.api.exception.ApiAuthenticationEntryPoint;
import com.itel.fititel.application.exception.ResourceNotFoundException;
import com.itel.fititel.application.service.CustomUserDetailsService;
import com.itel.fititel.application.service.FlipbookService;
import com.itel.fititel.application.service.JwtService;
import com.itel.fititel.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link FlipbookController}: the GET is public (same rule
 * as GET /editions/**); the service is mocked.
 */
@WebMvcTest(FlipbookController.class)
@Import({SecurityConfig.class, ApiAuthenticationEntryPoint.class, ApiAccessDeniedHandler.class})
class FlipbookControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    FlipbookService flipbookService;

    @MockitoBean
    JwtService jwtService;

    @MockitoBean
    CustomUserDetailsService customUserDetailsService;

    @Test
    void getFlipbookIsPublicAndReturnsStructure() throws Exception {
        FlipbookResponse response = new FlipbookResponse(
                "PRONTO",
                LocalDateTime.now(),
                List.of(new FlipbookPageSummary(1, "CAPA"), new FlipbookPageSummary(2, "CONTEUDO")));
        when(flipbookService.getByEdition(eq(7L))).thenReturn(response);

        mockMvc.perform(get("/api/v1/editions/7/flipbook"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.processingState").value("PRONTO"))
                .andExpect(jsonPath("$.pages[0].order").value(1))
                .andExpect(jsonPath("$.pages[0].type").value("CAPA"))
                .andExpect(jsonPath("$.pages[1].type").value("CONTEUDO"));
    }

    @Test
    void getFlipbookReturns404WhenAbsent() throws Exception {
        when(flipbookService.getByEdition(eq(99L)))
                .thenThrow(new ResourceNotFoundException("Flipbook", 99L));

        mockMvc.perform(get("/api/v1/editions/99/flipbook"))
                .andExpect(status().isNotFound());
    }
}
