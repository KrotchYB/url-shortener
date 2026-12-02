package com.berden.url_shortener.dto;

import com.berden.url_shortener.domain.entity.UrlStatus;

import java.time.Instant;

public record UrlDetailsResponse(
    String shortCode,
    String shortUrl,
    String originalUrl,
    UrlStatus status,
    boolean customAlias,
    Instant createdAt,
    Instant updatedAt,
    Instant expiresAt
) {
}
