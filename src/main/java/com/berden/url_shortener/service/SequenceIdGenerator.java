package com.berden.url_shortener.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.locks.ReentrantLock;

@Service
public class SequenceIdGenerator {

    private static final long BLOCK_SIZE = 50L;

    private final JdbcTemplate jdbcTemplate;
    private final ReentrantLock lock = new ReentrantLock();

    private long nextId = 0L;
    private long blockEnd = -1L;

    public SequenceIdGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long nextId() {
        lock.lock();
        try {
            if (nextId > blockEnd) {
                Long baseValue = jdbcTemplate.queryForObject("SELECT nextval('url_id_seq')", Long.class);
                if (baseValue == null) {
                    throw new IllegalStateException("PostgreSQL sequence 'url_id_seq' returned null");
                }
                this.nextId = baseValue;
                this.blockEnd = baseValue + BLOCK_SIZE - 1;
            }
            return nextId++;
        } finally {
            lock.unlock();
        }
    }
}
