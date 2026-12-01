package com.berden.url_shortener.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.shortener")
public record ShortenerProperties(
    @NotBlank String baseUrl,
    @Positive int cacheTtlHours,
    @Positive int negativeCacheTtlMinutes,
    long idObfuscationSecret,
    @NotBlank String adminApiKey,
    @Valid @NotNull RateLimit rateLimit
) {
    public record RateLimit(
        @Positive int shortenCapacity,
        @Positive int shortenRefillPerMinute,
        @Positive int redirectCapacity,
        @Positive int redirectRefillPerMinute
    ) {
    }
}
