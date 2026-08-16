package com.sherwinzeng.mementomed.identity.infrastructure.avatar;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.binding.SocialAvatarContentFetcher;

/**
 * SSRF-resistant HTTP adapter for importing bounded social provider avatars.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class SecureHttpSocialAvatarContentFetcher implements SocialAvatarContentFetcher {
    private static final int MAX_AVATAR_BYTES = 5 * 1024 * 1024;
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(8);

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(CONNECT_TIMEOUT)
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    /**
     * Downloads one HTTPS avatar while rejecting local network destinations and oversized bodies.
     *
     * @param sourceUrl provider avatar URL
     * @return downloaded avatar bytes
     */
    @Override
    public Optional<byte[]> fetch(String sourceUrl) {
        if (!StringUtils.hasText(sourceUrl)) {
            return Optional.empty();
        }
        URI uri = validateUri(sourceUrl.trim());
        validatePublicDestination(uri.getHost());
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(REQUEST_TIMEOUT)
                .header("Accept", "image/avif,image/webp,image/png,image/jpeg")
                .GET()
                .build();
        try {
            HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Provider avatar returned HTTP " + response.statusCode());
            }
            long declaredLength = response.headers().firstValueAsLong("Content-Length").orElse(-1L);
            if (declaredLength > MAX_AVATAR_BYTES) {
                throw new IllegalStateException("Provider avatar exceeds the maximum size");
            }
            try (InputStream content = response.body()) {
                byte[] bytes = content.readNBytes(MAX_AVATAR_BYTES + 1);
                if (bytes.length == 0 || bytes.length > MAX_AVATAR_BYTES) {
                    throw new IllegalStateException("Provider avatar is empty or oversized");
                }
                return Optional.of(bytes);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Provider avatar download was interrupted", exception);
        } catch (IOException exception) {
            throw new IllegalStateException("Provider avatar download failed", exception);
        }
    }

    private URI validateUri(String sourceUrl) {
        URI uri = URI.create(sourceUrl);
        if (!"https".equalsIgnoreCase(uri.getScheme())
                || !StringUtils.hasText(uri.getHost())
                || uri.getUserInfo() != null) {
            throw new IllegalArgumentException("Provider avatar must use an absolute HTTPS URL");
        }
        return uri;
    }

    private void validatePublicDestination(String host) {
        Objects.requireNonNull(host, "host must not be null");
        try {
            for (InetAddress address : InetAddress.getAllByName(host)) {
                if (address.isAnyLocalAddress()
                        || address.isLoopbackAddress()
                        || address.isLinkLocalAddress()
                        || address.isSiteLocalAddress()
                        || address.isMulticastAddress()
                        || isIpv6UniqueLocal(address)) {
                    throw new IllegalArgumentException("Provider avatar host resolves to a non-public address");
                }
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Provider avatar host could not be resolved", exception);
        }
    }

    private boolean isIpv6UniqueLocal(InetAddress address) {
        byte[] bytes = address.getAddress();
        return bytes.length == 16 && (bytes[0] & 0xFE) == 0xFC;
    }
}
