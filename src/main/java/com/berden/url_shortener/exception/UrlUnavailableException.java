package com.berden.url_shortener.exception;

import org.springframework.http.HttpStatus;

public class UrlUnavailableException extends ShortenerException {
    public UrlUnavailableException(String message) {
        super(HttpStatus.GONE, "URL_UNAVAILABLE", message);
    }
}
