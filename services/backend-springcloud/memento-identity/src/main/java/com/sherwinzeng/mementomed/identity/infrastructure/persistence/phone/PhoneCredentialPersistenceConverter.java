package com.sherwinzeng.mementomed.identity.infrastructure.persistence.phone;

import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredential;

/**
 * Converts phone credentials between domain and persistence models.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class PhoneCredentialPersistenceConverter {
    private PhoneCredentialPersistenceConverter() {
    }

    /**
     * Converts a persistence entity into a domain phone credential.
     *
     * @param entity persistence entity
     * @return domain phone credential
     */
    static PhoneCredential toDomain(PhoneCredentialEntity entity) {
        return new PhoneCredential(
                entity.getId(),
                entity.getUserId(),
                entity.getPhoneNumberHash(),
                entity.getPhoneNumberEncrypted(),
                Boolean.TRUE.equals(entity.getVerified()),
                entity.getBoundAt(),
                entity.getLastLoginAt()
        );
    }

    /**
     * Converts a domain phone credential into a persistence entity.
     *
     * @param phoneCredential domain phone credential
     * @return persistence entity
     */
    static PhoneCredentialEntity toEntity(PhoneCredential phoneCredential) {
        PhoneCredentialEntity entity = new PhoneCredentialEntity();
        entity.setId(phoneCredential.id());
        entity.setUserId(phoneCredential.userId());
        entity.setPhoneNumberHash(phoneCredential.phoneNumberHash());
        entity.setPhoneNumberEncrypted(phoneCredential.phoneNumberEncrypted());
        entity.setVerified(phoneCredential.verified());
        entity.setBoundAt(phoneCredential.boundAt());
        entity.setLastLoginAt(phoneCredential.lastLoginAt());
        return entity;
    }
}
