package com.itel.fititel.api.controller;

import com.itel.fititel.api.dto.edition.ArticleResponse;
import com.itel.fititel.api.dto.edition.EditionResponse;
import com.itel.fititel.api.dto.edition.TagsResponse;
import com.itel.fititel.api.exception.ApiAccessDeniedHandler;
import com.itel.fititel.api.exception.ApiAuthenticationEntryPoint;
import com.itel.fititel.application.service.CustomUserDetailsService;
import com.itel.fititel.application.service.EditionArticleService;
import com.itel.fititel.application.service.EditionService;
import com.itel.fititel.application.service.EditionTagService;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link EditionController}: public reads, ADMIN-only
 * writes (method security), and DTO validation — for editions, tags and
 * articles.
 */
@WebMvcTest(EditionController.class)
@Import({SecurityConfig.class, ApiAuthenticationEntryPoint.class, ApiAccessDeniedHandler.class,
        EditionControllerTest.MethodSecurityConfig.class})
class EditionControllerTest {

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityConfig {
    }

    private static final String VALID_EDITION = """
            {"magazineId":1,"theme":"Tema","price":290000,"number":5,"releaseDate":"2026-05-01","free":false,"published":false}
            """;
    private static final String VALID_ARTICLE = """
            {"title":"Artigo","description":"Desc","page":12,"order":1}
            """;

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    EditionService editionService;

    @MockitoBean
    EditionTagService tagService;

    @MockitoBean
    EditionArticleService articleService;

    @MockitoBean
    JwtService jwtService;

    @MockitoBean
    CustomUserDetailsService customUserDetailsService;

    private EditionResponse sampleEdition() {
        return new EditionResponse(10L, "Tema", "Lema", "Desc", 290000L, 0, 5,
                LocalDate.of(2026, 5, 1), false, false, 1L, "FITITEL", null);
    }

    // ---------- editions ----------

    @Test
    void listIsPublic() throws Exception {
        when(editionService.listVisible(any(), any(), any(), any(), any())).thenReturn(Page.empty());
        mockMvc.perform(get("/api/v1/editions")).andExpect(status().isOk());
    }

    @Test
    void getByIdIsPublic() throws Exception {
        when(editionService.getVisibleById(anyLong(), any())).thenReturn(sampleEdition());
        mockMvc.perform(get("/api/v1/editions/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.magazineName").value("FITITEL"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanCreate() throws Exception {
        when(editionService.create(any())).thenReturn(sampleEdition());
        mockMvc.perform(post("/api/v1/editions").contentType("application/json").content(VALID_EDITION))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    @WithMockUser(roles = "EDITOR")
    void editorCanCreate() throws Exception {
        when(editionService.create(any())).thenReturn(sampleEdition());
        mockMvc.perform(post("/api/v1/editions").contentType("application/json").content(VALID_EDITION))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createWithInvalidBodyReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/editions").contentType("application/json")
                        .content("{\"magazineId\":1,\"price\":290000,\"number\":5,\"releaseDate\":\"2026-05-01\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "LEITOR")
    void readerCannotCreate() throws Exception {
        mockMvc.perform(post("/api/v1/editions").contentType("application/json").content(VALID_EDITION))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousCannotCreate() throws Exception {
        mockMvc.perform(post("/api/v1/editions").contentType("application/json").content(VALID_EDITION))
                .andExpect(status().isUnauthorized());
    }

    // ---------- tags ----------

    @Test
    void listTagsIsPublic() throws Exception {
        when(tagService.listTags(anyLong())).thenReturn(new TagsResponse(List.of("Tecnologia")));
        mockMvc.perform(get("/api/v1/editions/10/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags[0]").value("Tecnologia"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanAddTag() throws Exception {
        when(tagService.addTag(anyLong(), any())).thenReturn(new TagsResponse(List.of("Tecnologia")));
        mockMvc.perform(post("/api/v1/editions/10/tags").contentType("application/json").content("{\"tag\":\"Tecnologia\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tags[0]").value("Tecnologia"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void addTagWithBlankReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/editions/10/tags").contentType("application/json").content("{\"tag\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "LEITOR")
    void readerCannotAddTag() throws Exception {
        mockMvc.perform(post("/api/v1/editions/10/tags").contentType("application/json").content("{\"tag\":\"Tecnologia\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousCannotAddTag() throws Exception {
        mockMvc.perform(post("/api/v1/editions/10/tags").contentType("application/json").content("{\"tag\":\"Tecnologia\"}"))
                .andExpect(status().isUnauthorized());
    }

    // ---------- articles ----------

    @Test
    void listArticlesIsPublic() throws Exception {
        when(articleService.listArticles(anyLong())).thenReturn(List.of());
        mockMvc.perform(get("/api/v1/editions/10/articles")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanCreateArticle() throws Exception {
        when(articleService.createArticle(anyLong(), any()))
                .thenReturn(new ArticleResponse(1L, "Artigo", "Desc", 12, 1));
        mockMvc.perform(post("/api/v1/editions/10/articles").contentType("application/json").content(VALID_ARTICLE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createArticleWithBlankTitleReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/editions/10/articles").contentType("application/json")
                        .content("{\"description\":\"Desc\",\"page\":12,\"order\":1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "LEITOR")
    void readerCannotCreateArticle() throws Exception {
        mockMvc.perform(post("/api/v1/editions/10/articles").contentType("application/json").content(VALID_ARTICLE))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousCannotCreateArticle() throws Exception {
        mockMvc.perform(post("/api/v1/editions/10/articles").contentType("application/json").content(VALID_ARTICLE))
                .andExpect(status().isUnauthorized());
    }
}
