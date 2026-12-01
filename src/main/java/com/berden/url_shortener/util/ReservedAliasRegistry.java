package com.berden.url_shortener.util;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.regex.Pattern;

@Component
public class ReservedAliasRegistry {

    private static final Pattern VALID_ALIAS_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]{3,32}$");

    private static final Set<String> RESERVED_ALIASES = Set.of(
        "api",
        "v1",
        "v3",
        "actuator",
        "health",
        "metrics",
        "prometheus",
        "swagger-ui",
        "api-docs",
        "admin",
        "login",
        "logout",
        "error",
        "favicon.ico",
        "robots.txt",
        "static",
        "assets"
    );

    public boolean isValidFormat(String alias) {
        return alias != null && VALID_ALIAS_PATTERN.matcher(alias).matches();
    }

    public boolean isReserved(String alias) {
        if (alias == null) {
            return false;
        }
        return RESERVED_ALIASES.contains(alias.toLowerCase());
    }
}
