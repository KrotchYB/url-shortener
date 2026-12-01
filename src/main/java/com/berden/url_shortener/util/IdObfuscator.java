package com.berden.url_shortener.util;

import com.berden.url_shortener.config.ShortenerProperties;
import org.springframework.stereotype.Component;

/**
 * 40-bit Feistel Ağı (20-bit sol, 20-bit sağ) kullanarak sıralı veritabanı ID'lerini
 * tahmin edilemez, ancak sıfır çakışmalı (bijective) şekilde karıştırır.
 * Kapasite: 2^40 (~1.09 trilyon benzersiz ID).
 */
@Component
public class IdObfuscator {

    private static final int HALF_BITS = 20;
    private static final long HALF_MASK = (1L << HALF_BITS) - 1;
    private static final long MAX_ID = (1L << (HALF_BITS * 2)) - 1;
    private static final int ROUNDS = 4;

    private final long secretKey;

    public IdObfuscator(ShortenerProperties properties) {
        this.secretKey = properties.idObfuscationSecret();
    }

    public long obfuscate(long id) {
        if (id < 0 || id > MAX_ID) {
            throw new IllegalArgumentException("ID must be between 0 and " + MAX_ID);
        }

        long left = (id >>> HALF_BITS) & HALF_MASK;
        long right = id & HALF_MASK;

        for (int round = 0; round < ROUNDS; round++) {
            long nextLeft = right;
            long nextRight = left ^ roundFunction(right, round);
            left = nextLeft;
            right = nextRight;
        }

        return (left << HALF_BITS) | right;
    }

    public long deobfuscate(long obfuscatedId) {
        if (obfuscatedId < 0 || obfuscatedId > MAX_ID) {
            throw new IllegalArgumentException("Obfuscated ID out of 40-bit range");
        }

        long left = (obfuscatedId >>> HALF_BITS) & HALF_MASK;
        long right = obfuscatedId & HALF_MASK;

        for (int round = ROUNDS - 1; round >= 0; round--) {
            long prevRight = left;
            long prevLeft = right ^ roundFunction(prevRight, round);
            left = prevLeft;
            right = prevRight;
        }

        return (left << HALF_BITS) | right;
    }

    private long roundFunction(long value, int round) {
        long x = value ^ (secretKey + (round * 0x9E3779B97F4A7C15L));
        // MurmurHash3 karıştırma adımları
        x = (x ^ (x >>> 16)) * 0x85EBCA6BL;
        x = (x ^ (x >>> 13)) * 0xC2B2AE35L;
        x = x ^ (x >>> 16);
        return x & HALF_MASK;
    }
}
