package com.sherwinzeng.mementomed.identity.application.account;

import java.util.Objects;

/**
 * Validated identity avatar binary passed to object storage infrastructure.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param content validated image bytes
 * @param contentType detected image media type
 * @param extension normalized image extension
 */
public record IdentityAvatarBinary(byte[] content, String contentType, String extension) {
    /**
     * Creates an immutable defensive copy of validated avatar content.
     */
    public IdentityAvatarBinary {
        Objects.requireNonNull(content, "content must not be null");
        Objects.requireNonNull(contentType, "contentType must not be null");
        Objects.requireNonNull(extension, "extension must not be null");
        content = content.clone();
    }

    /**
     * Returns a defensive copy to prevent storage adapters from mutating application state.
     *
     * @return copied avatar bytes
     */
    @Override
    public byte[] content() {
        return content.clone();
    }
}
