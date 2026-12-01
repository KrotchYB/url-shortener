package com.berden.url_shortener.domain.repository;

import com.berden.url_shortener.domain.entity.UrlMapping;
import com.berden.url_shortener.domain.entity.UrlStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {

    Optional<UrlMapping> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    // Tekilleştirme sorgusu: idx_url_mappings_dedup kısmi indeksini kullanır
    Optional<UrlMapping> findFirstByOriginalUrlHashAndStatusAndCustomAliasFalseAndExpiresAtIsNull(
        String originalUrlHash,
        UrlStatus status
    );

    // Süresi dolmuş aktif linkleri toplu olarak EXPIRED durumuna çekmek için (Faz 6 ShedLock job'ında kullanılacak)
    @Modifying
    @Query("""
            UPDATE UrlMapping u
            SET u.status = com.berden.url_shortener.domain.entity.UrlStatus.EXPIRED,
                u.updatedAt = :now
            WHERE u.status = com.berden.url_shortener.domain.entity.UrlStatus.ACTIVE
              AND u.expiresAt IS NOT NULL
              AND u.expiresAt <= :now
            """)
    int expireElapsedUrls(@Param("now") Instant now);

    // Süresi dolanların Redis önbelleğinden de silinebilmesi için kısa kodlarını döner
    @Query("""
            SELECT u.shortCode
            FROM UrlMapping u
            WHERE u.status = com.berden.url_shortener.domain.entity.UrlStatus.ACTIVE
              AND u.expiresAt IS NOT NULL
              AND u.expiresAt <= :now
            """)
    List<String> findElapsedActiveShortCodes(@Param("now") Instant now);
}
