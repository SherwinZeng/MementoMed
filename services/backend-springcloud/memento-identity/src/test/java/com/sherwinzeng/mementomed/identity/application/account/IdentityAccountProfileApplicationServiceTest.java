package com.sherwinzeng.mementomed.identity.application.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccount;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccountRepository;
import com.sherwinzeng.mementomed.identity.domain.auth.SocialLoginProvider;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDevice;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDeviceRepository;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredential;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;
import com.sherwinzeng.mementomed.identity.domain.profile.ClinicalTrainingStage;
import com.sherwinzeng.mementomed.identity.domain.profile.MedicalLearnerProfile;
import com.sherwinzeng.mementomed.identity.domain.profile.MedicalLearnerProfileRepository;
import com.sherwinzeng.mementomed.identity.domain.profile.PrimaryMedicalDepartment;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityAccountStatus;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Unit tests for identity account profile queries.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class IdentityAccountProfileApplicationServiceTest {
    /**
     * Ensures the current account profile is loaded from identity persistence instead of token claims.
     */
    @Test
    void getProfileShouldReturnPersistedIdentityUserAndBoundProviders() {
        Instant loginAt = Instant.parse("2026-08-13T04:30:00Z");
        InMemoryIdentityUserRepository identityUserRepository = new InMemoryIdentityUserRepository();
        identityUserRepository.save(new IdentityUser(
                7L,
                "usr_profile_001",
                "Mingming Clinical Learner",
                "https://cdn.mingmingzeng.com/avatar.png",
                IdentityAccountStatus.ENABLED,
                "ALIPAY",
                loginAt
        ));
        InMemorySocialAccountRepository socialAccountRepository = new InMemorySocialAccountRepository();
        socialAccountRepository.save(new SocialAccount(
                1L,
                7L,
                SocialLoginProvider.ALIPAY,
                "hash-alipay",
                "encrypted-alipay",
                null,
                null,
                null,
                null,
                true,
                loginAt,
                loginAt
        ));
        InMemoryPhoneCredentialRepository phoneCredentialRepository = new InMemoryPhoneCredentialRepository();
        phoneCredentialRepository.save(new PhoneCredential(
                3L,
                7L,
                "phone-hash",
                "phone-encrypted",
                true,
                loginAt,
                loginAt
        ));
        IdentityAccountProfileApplicationService service = new IdentityAccountProfileApplicationService(
                identityUserRepository,
                socialAccountRepository,
                phoneCredentialRepository,
                new EmptyIdentityDeviceRepository(),
                new InMemoryMedicalLearnerProfileRepository()
        );

        IdentityAccountProfile profile = service.getProfile(" usr_profile_001 ");

        assertThat(profile.publicUserId()).isEqualTo("usr_profile_001");
        assertThat(profile.displayName()).isEqualTo("Mingming Clinical Learner");
        assertThat(profile.avatarUrl()).isEqualTo("https://cdn.mingmingzeng.com/avatar.png");
        assertThat(profile.accountStatus()).isEqualTo("ENABLED");
        assertThat(profile.registrationProvider()).isEqualTo("ALIPAY");
        assertThat(profile.lastLoginAt()).isEqualTo(loginAt);
        assertThat(profile.phoneBound()).isTrue();
        assertThat(profile.trustedDeviceEnabled()).isFalse();
        assertThat(profile.boundProviders()).containsExactly("ALIPAY");
        assertThat(profile.clinicalTrainingStage()).isNull();
        assertThat(profile.primaryDepartment()).isNull();
    }

    /**
     * Ensures personal information updates both the account nickname and medical learner profile.
     */
    @Test
    void updateProfileShouldPersistMedicalLearnerAttributes() {
        InMemoryIdentityUserRepository identityUserRepository = new InMemoryIdentityUserRepository();
        identityUserRepository.save(new IdentityUser(
                9L,
                "usr_profile_update",
                "Original learner",
                null,
                IdentityAccountStatus.ENABLED,
                "PHONE",
                Instant.parse("2026-08-16T02:00:00Z")
        ));
        InMemoryMedicalLearnerProfileRepository learnerProfileRepository =
                new InMemoryMedicalLearnerProfileRepository();
        IdentityAccountProfileApplicationService service = new IdentityAccountProfileApplicationService(
                identityUserRepository,
                new InMemorySocialAccountRepository(),
                new InMemoryPhoneCredentialRepository(),
                new EmptyIdentityDeviceRepository(),
                learnerProfileRepository
        );

        IdentityAccountProfile updatedProfile = service.updateProfile(
                "usr_profile_update",
                null,
                new UpdateIdentityAccountProfileCommand(
                        "Sherwin",
                        ClinicalTrainingStage.RESIDENT_PHYSICIAN,
                        PrimaryMedicalDepartment.CARDIOVASCULAR_MEDICINE
                )
        );

        assertThat(updatedProfile.displayName()).isEqualTo("Sherwin");
        assertThat(updatedProfile.clinicalTrainingStage()).isEqualTo("resident_physician");
        assertThat(updatedProfile.primaryDepartment()).isEqualTo("cardiovascular_medicine");
        assertThat(learnerProfileRepository.findByUserId(9L)).isPresent();
    }

    /**
     * Ensures missing local identity data is translated to a stable application exception.
     */
    @Test
    void getProfileShouldRejectUnknownPublicUserId() {
        IdentityAccountProfileApplicationService service = new IdentityAccountProfileApplicationService(
                new InMemoryIdentityUserRepository(),
                new InMemorySocialAccountRepository(),
                new InMemoryPhoneCredentialRepository(),
                new EmptyIdentityDeviceRepository(),
                new InMemoryMedicalLearnerProfileRepository()
        );

        assertThatThrownBy(() -> service.getProfile("usr_missing"))
                .isInstanceOf(AccountProfileException.class)
                .hasMessageContaining("profile was not found");
    }

    private static final class InMemoryIdentityUserRepository implements IdentityUserRepository {
        private final List<IdentityUser> users = new ArrayList<>();

        @Override
        public Optional<IdentityUser> findById(Long userId) {
            return users.stream()
                    .filter(user -> user.id().equals(userId))
                    .findFirst();
        }

        @Override
        public Optional<IdentityUser> findByPublicUserId(String publicUserId) {
            return users.stream()
                    .filter(user -> user.publicUserId().equals(publicUserId.trim()))
                    .findFirst();
        }

        @Override
        public IdentityUser save(IdentityUser user) {
            users.removeIf(existingUser -> existingUser.id().equals(user.id()));
            users.add(user);
            return user;
        }
    }

    private static final class EmptyIdentityDeviceRepository implements IdentityDeviceRepository {
        @Override
        public IdentityDevice save(IdentityDevice device) {
            return device;
        }

        @Override
        public Optional<IdentityDevice> findByUserIdAndInstallationIdHash(Long userId, String installationIdHash) {
            return Optional.empty();
        }

        @Override
        public Optional<IdentityDevice> findByPublicDeviceId(String publicDeviceId) {
            return Optional.empty();
        }

        @Override
        public List<IdentityDevice> findByUserId(Long userId) {
            return List.of();
        }
    }

    private static final class InMemoryMedicalLearnerProfileRepository
            implements MedicalLearnerProfileRepository {
        private MedicalLearnerProfile profile;

        @Override
        public Optional<MedicalLearnerProfile> findByUserId(Long userId) {
            if (profile == null || !profile.userId().equals(userId)) {
                return Optional.empty();
            }
            return Optional.of(profile);
        }

        @Override
        public MedicalLearnerProfile save(MedicalLearnerProfile medicalLearnerProfile) {
            profile = medicalLearnerProfile.id() == null
                    ? new MedicalLearnerProfile(
                            1L,
                            medicalLearnerProfile.userId(),
                            medicalLearnerProfile.clinicalTrainingStage(),
                            medicalLearnerProfile.primaryMedicalDepartment()
                    )
                    : medicalLearnerProfile;
            return profile;
        }
    }

    private static final class InMemorySocialAccountRepository implements SocialAccountRepository {
        private final List<SocialAccount> socialAccounts = new ArrayList<>();

        @Override
        public Optional<SocialAccount> findByProviderIdentityHash(
                SocialLoginProvider provider,
                String providerUserIdHash,
                boolean sandbox
        ) {
            return socialAccounts.stream()
                    .filter(socialAccount -> socialAccount.provider() == provider)
                    .filter(socialAccount -> socialAccount.providerUserIdHash().equals(providerUserIdHash))
                    .filter(socialAccount -> socialAccount.sandbox() == sandbox)
                    .findFirst();
        }

        @Override
        public List<SocialAccount> findByProviderAndSandbox(
                SocialLoginProvider provider,
                boolean sandbox
        ) {
            return socialAccounts.stream()
                    .filter(socialAccount -> socialAccount.provider() == provider)
                    .filter(socialAccount -> socialAccount.sandbox() == sandbox)
                    .toList();
        }

        @Override
        public List<SocialAccount> findByUserId(Long userId) {
            return socialAccounts.stream()
                    .filter(socialAccount -> socialAccount.userId().equals(userId))
                    .toList();
        }

        @Override
        public Optional<SocialAccount> findByUserIdAndProvider(Long userId, SocialLoginProvider provider) {
            return socialAccounts.stream()
                    .filter(socialAccount -> socialAccount.userId().equals(userId))
                    .filter(socialAccount -> socialAccount.provider() == provider)
                    .findFirst();
        }

        @Override
        public SocialAccount save(SocialAccount socialAccount) {
            socialAccounts.removeIf(existingSocialAccount -> existingSocialAccount.id().equals(socialAccount.id()));
            socialAccounts.add(socialAccount);
            return socialAccount;
        }

        @Override
        public void deactivate(Long socialAccountId) {
            socialAccounts.removeIf(socialAccount -> socialAccount.id().equals(socialAccountId));
        }
    }

    private static final class InMemoryPhoneCredentialRepository implements PhoneCredentialRepository {
        private final List<PhoneCredential> phoneCredentials = new ArrayList<>();

        @Override
        public Optional<PhoneCredential> findByPhoneNumberHash(String phoneNumberHash) {
            return phoneCredentials.stream()
                    .filter(phoneCredential -> phoneCredential.phoneNumberHash().equals(phoneNumberHash))
                    .findFirst();
        }

        @Override
        public Optional<PhoneCredential> findByUserId(Long userId) {
            return phoneCredentials.stream()
                    .filter(phoneCredential -> phoneCredential.userId().equals(userId))
                    .filter(PhoneCredential::verified)
                    .findFirst();
        }

        @Override
        public boolean existsByUserId(Long userId) {
            return phoneCredentials.stream()
                    .anyMatch(phoneCredential -> phoneCredential.userId().equals(userId) && phoneCredential.verified());
        }

        @Override
        public PhoneCredential save(PhoneCredential phoneCredential) {
            phoneCredentials.removeIf(existingPhoneCredential -> existingPhoneCredential.id().equals(phoneCredential.id()));
            phoneCredentials.add(phoneCredential);
            return phoneCredential;
        }
    }
}
