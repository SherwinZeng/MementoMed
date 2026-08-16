package com.sherwinzeng.mementomed.identity.application.auth.binding;

import java.util.Optional;

/**
 * Application port for securely loading a provider avatar before OSS import.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface SocialAvatarContentFetcher {
    /**
     * Loads bounded image bytes from a verified provider profile URL.
     *
     * @param sourceUrl provider avatar URL
     * @return downloaded bytes, or empty when no source URL was supplied
     */
    Optional<byte[]> fetch(String sourceUrl);
}
