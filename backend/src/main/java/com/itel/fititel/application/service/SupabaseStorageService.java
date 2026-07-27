package com.itel.fititel.application.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URI;

/**
 * {@link StorageService} backed by Supabase Storage, used in the {@code dev}
 * profile. Objects are written to (and read from) a single bucket via the
 * Supabase Storage REST API.
 */
@Service
@Profile("dev")
public class SupabaseStorageService implements StorageService {

    private static final MediaType WEBP = MediaType.valueOf("image/webp");

    private final RestClient restClient;
    private final String supabaseUrl;
    private final String bucket;
    private final String serviceKey;

    @Autowired
    public SupabaseStorageService(@Value("${supabase.storage.url}") String supabaseUrl,
                                  @Value("${supabase.storage.bucket}") String bucket,
                                  @Value("${supabase.storage.service-key}") String serviceKey) {
        // Spring Boot does not expose a RestClient.Builder bean here, so build one
        // internally rather than depending on injection.
        this(RestClient.builder(), supabaseUrl, bucket, serviceKey);
    }

    // Visible for testing: lets a MockRestServiceServer bind to the builder.
    SupabaseStorageService(RestClient.Builder restClientBuilder,
                           String supabaseUrl,
                           String bucket,
                           String serviceKey) {
        this.restClient = restClientBuilder.build();
        this.supabaseUrl = supabaseUrl;
        this.bucket = bucket;
        this.serviceKey = serviceKey;
    }

    @Override
    public String save(String objectKey, byte[] content) {
        restClient.post()
                .uri(objectUri(objectKey))
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .contentType(WEBP)
                .body(content)
                .retrieve()
                .toBodilessEntity();
        return "%s/storage/v1/object/public/%s/%s".formatted(supabaseUrl, bucket, objectKey);
    }

    @Override
    public byte[] read(String objectKey) {
        return restClient.get()
                .uri(objectUri(objectKey))
                .header(HttpHeaders.AUTHORIZATION, bearer())
                .retrieve()
                .body(byte[].class);
    }

    /**
     * Builds the Supabase object URI explicitly (rather than via a URI template)
     * so that the {@code /} separators inside {@code objectKey} — e.g.
     * {@code edicoes/1/pagina-001.webp} — are preserved as path segments instead
     * of being percent-encoded.
     */
    private URI objectUri(String objectKey) {
        return URI.create("%s/storage/v1/object/%s/%s".formatted(supabaseUrl, bucket, objectKey));
    }

    private String bearer() {
        return "Bearer " + serviceKey;
    }
}
