package com.berden.url_shortener.exception;

import org.springframework.http.HttpStatus;

public class UrlNotFoundException extends ShortenerException {
    public UrlNotFoundException(String shortCode) {
        super(HttpStatus.NOT_FOUND, "URL_NOT_FOUND", "Short URL not found: " + shortCode);
    }
}
