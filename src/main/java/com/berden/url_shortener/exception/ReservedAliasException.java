package com.berden.url_shortener.exception;

import org.springframework.http.HttpStatus;

public class ReservedAliasException extends ShortenerException {
    public ReservedAliasException(String message) {
        super(HttpStatus.BAD_REQUEST, "RESERVED_OR_INVALID_ALIAS", message);
    }
}
