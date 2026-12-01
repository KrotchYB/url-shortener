-- Hibernate @SequenceGenerator(allocationSize = 50) ile birebir uyumlu sequence
CREATE SEQUENCE IF NOT EXISTS url_id_seq
    START WITH 1000000
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 50;

CREATE TABLE url_mappings (
                              id                BIGINT       PRIMARY KEY DEFAULT nextval('url_id_seq'),
                              short_code        VARCHAR(32)  NOT NULL,
                              original_url      TEXT         NOT NULL,
                              original_url_hash CHAR(64)     NOT NULL,
                              status            VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE',
                              is_custom_alias   BOOLEAN      NOT NULL DEFAULT FALSE,
                              expires_at        TIMESTAMPTZ  NULL,
                              created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
                              updated_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
                              version           BIGINT       NOT NULL DEFAULT 0,

                              CONSTRAINT uq_url_mappings_short_code UNIQUE (short_code),
                              CONSTRAINT chk_url_mappings_status CHECK (status IN ('ACTIVE', 'DISABLED', 'EXPIRED'))
);

-- Tekilleştirme (Deduplication) için kısmi indeks:
-- Aktif, süresiz ve özel kısa isim olmayan linklerde aynı URL tekrar gelirse mevcut kodu döndürmek için
CREATE INDEX idx_url_mappings_dedup
    ON url_mappings (original_url_hash)
    WHERE status = 'ACTIVE' AND is_custom_alias = FALSE AND expires_at IS NULL;

-- Süresi dolmuş linkleri tarayan arka plan job'ı için kısmi indeks
CREATE INDEX idx_url_mappings_expires_at
    ON url_mappings (expires_at)
    WHERE status = 'ACTIVE' AND expires_at IS NOT NULL;
