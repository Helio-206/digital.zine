package com.itel.fititel.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Verifies the Supabase Storage request wiring (URI, auth, content type, body)
 * against a mocked HTTP server — no live Supabase involved.
 */
class SupabaseStorageServiceTest {

    private static final String URL = "https://project.supabase.co";
    private static final String BUCKET = "flipbook-fititel";
    private static final String KEY = "edicoes/1/pagina-001.webp";
    private static final String OBJECT_URI = URL + "/storage/v1/object/" + BUCKET + "/" + KEY;

    private MockRestServiceServer server;
    private SupabaseStorageService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        service = new SupabaseStorageService(builder, URL, BUCKET, "svc-key");
    }

    @Test
    void save_uploadsBytesAndReturnsPublicUrl() {
        byte[] webp = "webp-content".getBytes(StandardCharsets.UTF_8);
        server.expect(requestTo(OBJECT_URI))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer svc-key"))
                .andExpect(header(HttpHeaders.CONTENT_TYPE, "image/webp"))
                .andExpect(content().bytes(webp))
                .andRespond(withSuccess());

        String publicUrl = service.save(KEY, webp);

        assertThat(publicUrl).isEqualTo(URL + "/storage/v1/object/public/" + BUCKET + "/" + KEY);
        server.verify();
    }

    @Test
    void read_returnsStoredBytes() {
        byte[] body = "stored-bytes".getBytes(StandardCharsets.UTF_8);
        server.expect(requestTo(OBJECT_URI))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer svc-key"))
                .andRespond(withSuccess(body, MediaType.valueOf("image/webp")));

        byte[] result = service.read(KEY);

        assertThat(result).isEqualTo(body);
        server.verify();
    }
}
