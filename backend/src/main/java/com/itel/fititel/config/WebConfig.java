package com.itel.fititel.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

/**
 * Serializes {@link org.springframework.data.domain.Page} responses through a
 * stable DTO ({@code content} + {@code page} metadata) instead of the internal
 * {@code PageImpl} shape, whose JSON structure Spring does not guarantee. Gives
 * the frontend a stable pagination contract.
 */
@Configuration
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
public class WebConfig {
}
