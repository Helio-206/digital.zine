package com.itel.fititel.api.controller;

import com.itel.fititel.api.dto.favorite.FavoriteResponse;
import com.itel.fititel.api.exception.ApiAccessDeniedHandler;
import com.itel.fititel.api.exception.ApiAuthenticationEntryPoint;
import com.itel.fititel.application.service.CustomUserDetailsService;
import com.itel.fititel.application.service.FavoriteService;
import com.itel.fititel.application.service.JwtService;
import com.itel.fititel.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link FavoriteController}: all endpoints require an
 * authenticated reader (URL-level security); the service is mocked.
 */
@WebMvcTest(FavoriteController.class)
@Import({SecurityConfig.class, ApiAuthenticationEntryPoint.class, ApiAccessDeniedHandler.class})
class FavoriteControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    FavoriteService favoriteService;

    @MockitoBean
    JwtService jwtService;

    @MockitoBean
    CustomUserDetailsService customUserDetailsService;

    @Test
    void anonymousCannotList() throws Exception {
        mockMvc.perform(get("/api/v1/users/me/favorites"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anonymousCannotAdd() throws Exception {
        mockMvc.perform(post("/api/v1/users/me/favorites/10"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "leitor@fititel.ao")
    void authenticatedCanList() throws Exception {
        when(favoriteService.listFavorites(any(), any())).thenReturn(Page.empty());
        mockMvc.perform(get("/api/v1/users/me/favorites"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "leitor@fititel.ao")
    void authenticatedCanAdd() throws Exception {
        when(favoriteService.addFavorite(any(), eq(10L)))
                .thenReturn(new FavoriteResponse(10L, LocalDateTime.now()));
        mockMvc.perform(post("/api/v1/users/me/favorites/10"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.editionId").value(10));
    }

    @Test
    @WithMockUser(username = "leitor@fititel.ao")
    void authenticatedCanRemove() throws Exception {
        mockMvc.perform(delete("/api/v1/users/me/favorites/10"))
                .andExpect(status().isNoContent());
        verify(favoriteService).removeFavorite(any(), eq(10L));
    }
}
