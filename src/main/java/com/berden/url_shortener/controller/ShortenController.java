package com.berden.url_shortener.controller;

import com.berden.url_shortener.dto.ShortenUrlRequest;
import com.berden.url_shortener.dto.ShortenUrlResponse;
import com.berden.url_shortener.dto.UrlDetailsResponse;
import com.berden.url_shortener.service.UrlShortenerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/urls")
@Tag(name = "URL Management", description = "URL kısaltma, sorgulama ve yaşam döngüsü yönetimi")
public class ShortenController {

    private final UrlShortenerService urlShortenerService;

    public ShortenController(UrlShortenerService urlShortenerService) {
        this.urlShortenerService = urlShortenerService;
    }

    @PostMapping
    @Operation(summary = "Yeni kısa URL oluştur veya mevcut süresiz linki döndür")
    public ResponseEntity<ShortenUrlResponse> shortenUrl(@Valid @RequestBody ShortenUrlRequest request) {
        ShortenUrlResponse response = urlShortenerService.shortenUrl(request);

        if (response.deduplicated()) {
            return ResponseEntity.ok(response);
        }

        return ResponseEntity
            .created(URI.create(response.shortUrl()))
            .body(response);
    }

    @GetMapping("/{shortCode}")
    @Operation(
        summary = "Kısa URL detaylarını getir (Admin API Key gerektirir)",
        security = @SecurityRequirement(name = "ApiKeyAuth")
    )
    public ResponseEntity<UrlDetailsResponse> getUrlDetails(@PathVariable String shortCode) {
        return ResponseEntity.ok(urlShortenerService.getUrlDetails(shortCode));
    }

    @DeleteMapping("/{shortCode}")
    @Operation(
        summary = "Kısa URL'yi kalıcı olarak pasife al (Soft Disable - Admin API Key gerektirir)",
        security = @SecurityRequirement(name = "ApiKeyAuth")
    )
    public ResponseEntity<Void> disableUrl(@PathVariable String shortCode) {
        urlShortenerService.disableUrl(shortCode);
        return ResponseEntity.noContent().build();
    }
}
