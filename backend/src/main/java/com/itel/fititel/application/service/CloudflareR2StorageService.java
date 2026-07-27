package com.itel.fititel.application.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/**
 * Production {@link StorageService} backed by Cloudflare R2. Kept as a stub for
 * now: R2 is S3-compatible and will be implemented with the AWS SDK v2 once the
 * production storage is provisioned. Loading the {@code prod} profile must not
 * fail, hence the bean exists but every operation is unsupported.
 */
@Service
@Profile("prod")
public class CloudflareR2StorageService implements StorageService {

    private static final String NOT_IMPLEMENTED =
            "Cloudflare R2 storage is not implemented yet (see flipbook microservice guide).";

    @Override
    public String save(String objectKey, byte[] content) {
        throw new UnsupportedOperationException(NOT_IMPLEMENTED);
    }

    @Override
    public byte[] read(String objectKey) {
        throw new UnsupportedOperationException(NOT_IMPLEMENTED);
    }
}
