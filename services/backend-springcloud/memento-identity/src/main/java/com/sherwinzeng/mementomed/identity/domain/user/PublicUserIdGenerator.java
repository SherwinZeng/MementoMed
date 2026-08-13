package com.sherwinzeng.mementomed.identity.domain.user;

/**
 * Domain service port for generating public user identifiers exposed to clients.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface PublicUserIdGenerator {
    /**
     * Generates one non-sequential public user identifier.
     *
     * @return public user identifier safe for clients and logs
     */
    String generate();
}
