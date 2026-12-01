-- Declarative Partitioning: Partitioned tablolarda Primary Key mutlaka partition anahtarını (clicked_at) içerir
CREATE TABLE click_events (
                              id          BIGINT GENERATED ALWAYS AS IDENTITY,
                              short_code  VARCHAR(32)  NOT NULL,
                              clicked_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
                              ip_hash     CHAR(64)     NULL,
                              user_agent  VARCHAR(512) NULL,
                              referer     VARCHAR(512) NULL,
                              device_type VARCHAR(32)  NOT NULL DEFAULT 'UNKNOWN',

                              PRIMARY KEY (id, clicked_at)
) PARTITION BY RANGE (clicked_at);

CREATE TABLE click_events_2026_12 PARTITION OF click_events
    FOR VALUES FROM ('2026-12-01 00:00:00+00') TO ('2027-01-01 00:00:00+00');

CREATE TABLE click_events_2027_01 PARTITION OF click_events
    FOR VALUES FROM ('2027-01-01 00:00:00+00') TO ('2027-02-01 00:00:00+00');

CREATE TABLE click_events_default PARTITION OF click_events DEFAULT;

CREATE INDEX idx_click_events_short_code_time
    ON click_events (short_code, clicked_at DESC);

-- Milyonlarca satırda COUNT(*) atmamak için günlük özet tablosu
CREATE TABLE url_daily_stats (
                                 short_code  VARCHAR(32) NOT NULL,
                                 stat_date   DATE        NOT NULL,
                                 click_count BIGINT      NOT NULL DEFAULT 0,

                                 PRIMARY KEY (short_code, stat_date)
);
