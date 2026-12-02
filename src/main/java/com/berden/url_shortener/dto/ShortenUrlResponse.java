package com.berden.url_shortener.dto;

import com.berden.url_shortener.domain.entity.UrlStatus;

import java.time.Instant;

public record ShortenUrlResponse(
    String shortCode,
    String shortUrl,
    String originalUrl,
    UrlStatus status,
    boolean customAlias,
    boolean deduplicated,
    Instant createdAt,
    Instant expiresAt
) {
}
