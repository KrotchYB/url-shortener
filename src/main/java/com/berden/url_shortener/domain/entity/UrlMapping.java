package com.berden.url_shortener.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "url_mappings")
public class UrlMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "url_id_seq_gen")
    @SequenceGenerator(
        name = "url_id_seq_gen",
        sequenceName = "url_id_seq",
        allocationSize = 50
    )
    private Long id;

    @Column(name = "short_code", nullable = false, unique = true, length = 32)
    private String shortCode;

    @Column(name = "original_url", nullable = false, columnDefinition = "TEXT")
    private String originalUrl;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "original_url_hash", nullable = false, length = 64, columnDefinition = "CHAR(64)")
    private String originalUrlHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private UrlStatus status = UrlStatus.ACTIVE;

    @Column(name = "is_custom_alias", nullable = false)
    private boolean customAlias;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    protected UrlMapping() {
        // JPA için zorunlu parametresiz yapıcı
    }

    public UrlMapping(
        String shortCode,
        String originalUrl,
        String originalUrlHash,
        boolean customAlias,
        Instant expiresAt
    ) {
        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.originalUrlHash = originalUrlHash;
        this.customAlias = customAlias;
        this.expiresAt = expiresAt;
        this.status = UrlStatus.ACTIVE;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public boolean isExpiredAt(Instant referenceTime) {
        return this.status == UrlStatus.EXPIRED
            || (this.expiresAt != null && !this.expiresAt.isAfter(referenceTime));
    }

    public void disable() {
        this.status = UrlStatus.DISABLED;
    }

    public void markExpired() {
        this.status = UrlStatus.EXPIRED;
    }

    public Long getId() {
        return id;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getOriginalUrlHash() {
        return originalUrlHash;
    }

    public UrlStatus getStatus() {
        return status;
    }

    public boolean isCustomAlias() {
        return customAlias;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }
}
