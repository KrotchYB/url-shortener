package com.berden.url_shortener.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record ShortenUrlRequest(
    @Schema(description = "Kısaltılacak uzun web adresi", example = "https://github.com/spring-projects/spring-boot")
    @NotBlank(message = "originalUrl must not be blank")
    @Size(max = 2048, message = "originalUrl must not exceed 2048 characters")
    String originalUrl,

    @Schema(description = "İsteğe bağlı özel kısa isim (3-32 karakter)", example = "spring-repo")
    @Size(min = 3, max = 32, message = "customAlias must be between 3 and 32 characters")
    String customAlias,

    @Schema(description = "İsteğe bağlı son kullanma tarihi (UTC ISO-8601)", example = "2027-12-31T23:59:59Z")
    @Future(message = "expiresAt must be in the future")
    Instant expiresAt
) {
}
