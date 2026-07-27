package com.itel.fititel.application.service;

import com.itel.fititel.domain.entity.PageType;

/**
 * A page produced by the flipbook pipeline: its 1-based number, type, and the
 * public URL of its uploaded WebP image.
 */
public record RenderedPage(int number, PageType type, String imageUrl) {
}
