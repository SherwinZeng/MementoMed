package com.sherwinzeng.mementomed.identity.infrastructure.persistence.avatar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAsset;
import com.sherwinzeng.mementomed.identity.domain.avatar.IdentityAvatarAssetStatus;

/**
 * Unit tests for complete avatar lifecycle snapshot persistence.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class MyBatisIdentityAvatarAssetRepositoryTest {
    /**
     * Ensures retirement explicitly clears the unique active marker and advances the version.
     */
    @Test
    void saveShouldPersistNullActiveMarker() {
        IdentityAvatarAssetMapper mapper = mock(IdentityAvatarAssetMapper.class);
        when(mapper.updateLifecycle(any(IdentityAvatarAssetEntity.class))).thenReturn(1);
        MyBatisIdentityAvatarAssetRepository repository = new MyBatisIdentityAvatarAssetRepository(mapper);
        Instant createdAt = Instant.parse("2026-08-14T01:00:00Z");
        IdentityAvatarAsset activeAsset = new IdentityAvatarAsset(
                17L,
                "avatarasset001",
                23L,
                "identity/avatars/usr/avatarasset001.png",
                "https://cdn.mingmingzeng.com/avatar.png",
                "image/png",
                1024,
                IdentityAvatarAssetStatus.ACTIVE,
                null,
                1,
                createdAt,
                null,
                null,
                createdAt,
                createdAt
        );

        IdentityAvatarAsset savedAsset = repository.save(
                activeAsset.requestRetirement(Instant.parse("2026-08-14T02:00:00Z"))
        );

        ArgumentCaptor<IdentityAvatarAssetEntity> entityCaptor = ArgumentCaptor.forClass(
                IdentityAvatarAssetEntity.class
        );
        verify(mapper).updateLifecycle(entityCaptor.capture());
        assertThat(entityCaptor.getValue().getActiveMarker()).isNull();
        assertThat(savedAsset.status()).isEqualTo(IdentityAvatarAssetStatus.RETIREMENT_PENDING);
        assertThat(savedAsset.version()).isEqualTo(2);
    }
}
