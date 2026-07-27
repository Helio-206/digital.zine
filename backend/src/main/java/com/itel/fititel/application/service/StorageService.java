package com.itel.fititel.application.service;

/**
 * Object storage abstraction for flipbook page images. Backed by Supabase
 * Storage in {@code dev} and Cloudflare R2 in {@code prod}, both behind this
 * same contract so the processing pipeline stays storage-agnostic.
 */
public interface StorageService {

    /**
     * Stores the given bytes under {@code objectKey} and returns the public URL
     * from which the object can later be read.
     */
    String save(String objectKey, byte[] content);

    /**
     * Reads back the raw bytes previously stored under {@code objectKey}.
     */
    byte[] read(String objectKey);
}
