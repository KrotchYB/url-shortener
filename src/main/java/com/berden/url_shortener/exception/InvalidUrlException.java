package com.berden.url_shortener.exception;

import org.springframework.http.HttpStatus;

public class InvalidUrlException extends ShortenerException {
    public InvalidUrlException(String message) {
        super(HttpStatus.BAD_REQUEST, "INVALID_URL", message);
    }
}
