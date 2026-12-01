package com.berden.url_shortener.util;

import org.springframework.stereotype.Component;

@Component
public class Base62Encoder {

    private static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int BASE = ALPHABET.length();
    private static final int FIXED_CODE_LENGTH = 7;

    public String encode(long number) {
        if (number < 0) {
            throw new IllegalArgumentException("Number to encode must be non-negative");
        }

        StringBuilder sb = new StringBuilder(FIXED_CODE_LENGTH);
        long remaining = number;

        do {
            int remainder = (int) (remaining % BASE);
            sb.append(ALPHABET.charAt(remainder));
            remaining /= BASE;
        } while (remaining > 0);

        while (sb.length() < FIXED_CODE_LENGTH) {
            sb.append('0');
        }

        return sb.reverse().toString();
    }

    public long decode(String shortCode) {
        if (shortCode == null || shortCode.isEmpty()) {
            throw new IllegalArgumentException("Short code must not be null or empty");
        }

        long result = 0;
        for (int i = 0; i < shortCode.length(); i++) {
            int index = ALPHABET.indexOf(shortCode.charAt(i));
            if (index == -1) {
                throw new IllegalArgumentException("Invalid Base62 character: " + shortCode.charAt(i));
            }
            result = result * BASE + index;
        }
        return result;
    }
}
