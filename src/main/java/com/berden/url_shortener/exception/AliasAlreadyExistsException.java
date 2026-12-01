package com.berden.url_shortener.exception;

import org.springframework.http.HttpStatus;

public class AliasAlreadyExistsException extends ShortenerException {
    public AliasAlreadyExistsException(String alias) {
        super(HttpStatus.CONFLICT, "ALIAS_ALREADY_EXISTS", "Custom alias is already in use: " + alias);
    }
}
