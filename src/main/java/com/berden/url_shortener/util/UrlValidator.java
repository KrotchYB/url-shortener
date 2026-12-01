package com.berden.url_shortener.util;

import com.berden.url_shortener.config.ShortenerProperties;
import com.berden.url_shortener.exception.InvalidUrlException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.Set;

@Component
public class UrlValidator {

    private static final int MAX_URL_LENGTH = 2048;
    private static final Set<String> ALLOWED_SCHEMES = Set.of("http", "https");

    @FunctionalInterface
    public interface HostResolver {
        InetAddress[] resolve(String host) throws UnknownHostException;
    }

    private final String selfHost;
    private final HostResolver hostResolver;

    @Autowired
    public UrlValidator(ShortenerProperties properties) {
        this(properties, InetAddress::getAllByName);
    }

    // Birim testler için constructor overload
    public UrlValidator(ShortenerProperties properties, HostResolver hostResolver) {
        this.selfHost = extractSelfHost(properties.baseUrl());
        this.hostResolver = hostResolver;
    }

    public String validateAndNormalize(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new InvalidUrlException("URL must not be blank");
        }

        String trimmed = rawUrl.trim();
        if (trimmed.length() > MAX_URL_LENGTH) {
            throw new InvalidUrlException("URL length exceeds maximum limit of " + MAX_URL_LENGTH + " characters");
        }

        URI uri;
        try {
            uri = new URI(trimmed);
        } catch (URISyntaxException e) {
            throw new InvalidUrlException("Malformed URL syntax");
        }

        String scheme = uri.getScheme();
        if (scheme == null || !ALLOWED_SCHEMES.contains(scheme.toLowerCase(Locale.ROOT))) {
            throw new InvalidUrlException("Only HTTP and HTTPS schemes are supported");
        }

        if (uri.getRawUserInfo() != null) {
            throw new InvalidUrlException("URLs containing userinfo credentials are not allowed");
        }

        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            throw new InvalidUrlException("URL must contain a valid host");
        }

        String normalizedHost = host.toLowerCase(Locale.ROOT);
        if (normalizedHost.equals(selfHost)) {
            throw new InvalidUrlException("Shortening URLs pointing to this service is not allowed");
        }

        verifyHostIsPublic(normalizedHost);

        return uri.toString();
    }

    private void verifyHostIsPublic(String host) {
        try {
            InetAddress[] addresses = hostResolver.resolve(host);
            if (addresses.length == 0) {
                throw new InvalidUrlException("Host could not be resolved: " + host);
            }
            for (InetAddress address : addresses) {
                if (isPrivateOrRestrictedAddress(address)) {
                    throw new InvalidUrlException("Target host resolves to a restricted or internal network address");
                }
            }
        } catch (UnknownHostException e) {
            throw new InvalidUrlException("Host could not be resolved: " + host);
        }
    }

    private boolean isPrivateOrRestrictedAddress(InetAddress address) {
        if (address.isAnyLocalAddress()
            || address.isLoopbackAddress()
            || address.isLinkLocalAddress()
            || address.isSiteLocalAddress()
            || address.isMulticastAddress()) {
            return true;
        }

        byte[] raw = address.getAddress();
        if (raw.length == 4) {
            // IPv4 CGNAT aralığı: 100.64.0.0/10
            int first = raw[0] & 0xFF;
            int second = raw[1] & 0xFF;
            return first == 100 && (second >= 64 && second <= 127);
        } else if (raw.length == 16) {
            // IPv6 Unique Local Address: fc00::/7
            int first = raw[0] & 0xFE;
            return first == 0xFC;
        }
        return false;
    }

    private String extractSelfHost(String baseUrl) {
        URI baseUri = URI.create(baseUrl);
        return baseUri.getHost() != null ? baseUri.getHost().toLowerCase(Locale.ROOT) : "";
    }
}
