package com.berden.url_shortener.service;

import com.berden.url_shortener.config.ShortenerProperties;
import com.berden.url_shortener.domain.entity.UrlMapping;
import com.berden.url_shortener.domain.entity.UrlStatus;
import com.berden.url_shortener.domain.repository.UrlMappingRepository;
import com.berden.url_shortener.dto.ShortenUrlRequest;
import com.berden.url_shortener.dto.ShortenUrlResponse;
import com.berden.url_shortener.dto.UrlDetailsResponse;
import com.berden.url_shortener.exception.AliasAlreadyExistsException;
import com.berden.url_shortener.exception.ReservedAliasException;
import com.berden.url_shortener.exception.UrlNotFoundException;
import com.berden.url_shortener.exception.UrlUnavailableException;
import com.berden.url_shortener.util.Base62Encoder;
import com.berden.url_shortener.util.IdObfuscator;
import com.berden.url_shortener.util.ReservedAliasRegistry;
import com.berden.url_shortener.util.UrlHashUtil;
import com.berden.url_shortener.util.UrlValidator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class UrlShortenerService {

    private final UrlMappingRepository repository;
    private final SequenceIdGenerator idGenerator;
    private final IdObfuscator idObfuscator;
    private final Base62Encoder base62Encoder;
    private final UrlValidator urlValidator;
    private final UrlHashUtil urlHashUtil;
    private final ReservedAliasRegistry reservedAliasRegistry;
    private final String baseUrl;

    public UrlShortenerService(
        UrlMappingRepository repository,
        SequenceIdGenerator idGenerator,
        IdObfuscator idObfuscator,
        Base62Encoder base62Encoder,
        UrlValidator urlValidator,
        UrlHashUtil urlHashUtil,
        ReservedAliasRegistry reservedAliasRegistry,
        ShortenerProperties properties
    ) {
        this.repository = repository;
        this.idGenerator = idGenerator;
        this.idObfuscator = idObfuscator;
        this.base62Encoder = base62Encoder;
        this.urlValidator = urlValidator;
        this.urlHashUtil = urlHashUtil;
        this.reservedAliasRegistry = reservedAliasRegistry;
        this.baseUrl = normalizeBaseUrl(properties.baseUrl());
    }

    @Transactional
    public ShortenUrlResponse shortenUrl(ShortenUrlRequest request) {
        String normalizedUrl = urlValidator.validateAndNormalize(request.originalUrl());
        String urlHash = urlHashUtil.sha256Hex(normalizedUrl);
        boolean hasCustomAlias = request.customAlias() != null && !request.customAlias().isBlank();

        if (!hasCustomAlias && request.expiresAt() == null) {
            Optional<UrlMapping> existing = repository
                .findFirstByOriginalUrlHashAndStatusAndCustomAliasFalseAndExpiresAtIsNull(
                    urlHash,
                    UrlStatus.ACTIVE
                );
            if (existing.isPresent()) {
                return toShortenResponse(existing.get(), true);
            }
        }

        long generatedId = idGenerator.nextId();
        String shortCode = hasCustomAlias
            ? validateAndClaimCustomAlias(request.customAlias().trim())
            : generateUniqueShortCode(generatedId);

        UrlMapping mapping = new UrlMapping(
            generatedId,
            shortCode,
            normalizedUrl,
            urlHash,
            hasCustomAlias,
            request.expiresAt()
        );

        try {
            UrlMapping saved = repository.save(mapping);
            return toShortenResponse(saved, false);
        } catch (DataIntegrityViolationException ex) {
            if (hasCustomAlias) {
                throw new AliasAlreadyExistsException(shortCode);
            }
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public String resolveOriginalUrl(String shortCode) {
        UrlMapping mapping = repository.findByShortCode(shortCode)
            .orElseThrow(() -> new UrlNotFoundException(shortCode));

        if (mapping.getStatus() == UrlStatus.DISABLED) {
            throw new UrlUnavailableException("Short URL has been disabled: " + shortCode);
        }

        if (mapping.isExpiredAt(Instant.now())) {
            throw new UrlUnavailableException("Short URL has expired: " + shortCode);
        }

        return mapping.getOriginalUrl();
    }

    @Transactional(readOnly = true)
    public UrlDetailsResponse getUrlDetails(String shortCode) {
        UrlMapping mapping = repository.findByShortCode(shortCode)
            .orElseThrow(() -> new UrlNotFoundException(shortCode));

        UrlStatus effectiveStatus = mapping.isExpiredAt(Instant.now()) && mapping.getStatus() == UrlStatus.ACTIVE
            ? UrlStatus.EXPIRED
            : mapping.getStatus();

        return new UrlDetailsResponse(
            mapping.getShortCode(),
            buildFullShortUrl(mapping.getShortCode()),
            mapping.getOriginalUrl(),
            effectiveStatus,
            mapping.isCustomAlias(),
            mapping.getCreatedAt(),
            mapping.getUpdatedAt(),
            mapping.getExpiresAt()
        );
    }

    @Transactional
    public void disableUrl(String shortCode) {
        UrlMapping mapping = repository.findByShortCode(shortCode)
            .orElseThrow(() -> new UrlNotFoundException(shortCode));

        if (mapping.getStatus() != UrlStatus.DISABLED) {
            mapping.disable();
            repository.save(mapping);
        }
    }

    private String validateAndClaimCustomAlias(String alias) {
        if (!reservedAliasRegistry.isValidFormat(alias)) {
            throw new ReservedAliasException("Custom alias may only contain letters, digits, '-' or '_' (3-32 chars)");
        }
        if (reservedAliasRegistry.isReserved(alias)) {
            throw new ReservedAliasException("Custom alias is reserved by system routes: " + alias);
        }
        if (repository.existsByShortCode(alias)) {
            throw new AliasAlreadyExistsException(alias);
        }
        return alias;
    }

    private String generateUniqueShortCode(long id) {
        long obfuscated = idObfuscator.obfuscate(id);
        String candidate = base62Encoder.encode(obfuscated);

        // Çok düşük ihtimalle üretilen Base62 kod bir sistem kelimesine denk gelirse yeni ID al
        if (reservedAliasRegistry.isReserved(candidate)) {
            long nextId = idGenerator.nextId();
            return base62Encoder.encode(idObfuscator.obfuscate(nextId));
        }
        return candidate;
    }

    private ShortenUrlResponse toShortenResponse(UrlMapping mapping, boolean deduplicated) {
        return new ShortenUrlResponse(
            mapping.getShortCode(),
            buildFullShortUrl(mapping.getShortCode()),
            mapping.getOriginalUrl(),
            mapping.getStatus(),
            mapping.isCustomAlias(),
            deduplicated,
            mapping.getCreatedAt(),
            mapping.getExpiresAt()
        );
    }

    private String buildFullShortUrl(String shortCode) {
        return baseUrl + "/" + shortCode;
    }

    private String normalizeBaseUrl(String rawBaseUrl) {
        return rawBaseUrl.endsWith("/")
            ? rawBaseUrl.substring(0, rawBaseUrl.length() - 1)
            : rawBaseUrl;
    }
}
