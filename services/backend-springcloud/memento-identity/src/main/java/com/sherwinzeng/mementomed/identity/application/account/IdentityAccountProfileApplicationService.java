package com.sherwinzeng.mementomed.identity.application.account;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.identity.domain.auth.SocialAccountRepository;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDevice;
import com.sherwinzeng.mementomed.identity.domain.device.IdentityDeviceRepository;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneCredentialRepository;
import com.sherwinzeng.mementomed.identity.domain.profile.MedicalLearnerProfile;
import com.sherwinzeng.mementomed.identity.domain.profile.MedicalLearnerProfileRepository;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUser;
import com.sherwinzeng.mementomed.identity.domain.user.IdentityUserRepository;

/**
 * Application service for reading and revising the current identity account profile.
 *
 * <p>The profile is loaded from persistence after token verification. This keeps login token
 * issuing separate from user profile presentation under the identity bounded context.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class IdentityAccountProfileApplicationService {
    private final IdentityUserRepository identityUserRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final PhoneCredentialRepository phoneCredentialRepository;
    private final IdentityDeviceRepository identityDeviceRepository;
    private final MedicalLearnerProfileRepository medicalLearnerProfileRepository;

    @Autowired
    public IdentityAccountProfileApplicationService(
            IdentityUserRepository identityUserRepository,
            SocialAccountRepository socialAccountRepository,
            PhoneCredentialRepository phoneCredentialRepository,
            IdentityDeviceRepository identityDeviceRepository,
            MedicalLearnerProfileRepository medicalLearnerProfileRepository
    ) {
        this.identityUserRepository = Objects.requireNonNull(identityUserRepository, "identityUserRepository must not be null");
        this.socialAccountRepository = Objects.requireNonNull(socialAccountRepository, "socialAccountRepository must not be null");
        this.phoneCredentialRepository = Objects.requireNonNull(phoneCredentialRepository, "phoneCredentialRepository must not be null");
        this.identityDeviceRepository = Objects.requireNonNull(
                identityDeviceRepository,
                "identityDeviceRepository must not be null"
        );
        this.medicalLearnerProfileRepository = Objects.requireNonNull(
                medicalLearnerProfileRepository,
                "medicalLearnerProfileRepository must not be null"
        );
    }

    /**
     * Loads the current identity account profile by public user identifier.
     *
     * @param publicUserId public user identifier from the verified access token
     * @return current account profile
     */
    public IdentityAccountProfile getProfile(String publicUserId) {
        return getProfile(publicUserId, null);
    }

    /**
     * Loads the current identity account profile and resolves the calling device trust state.
     *
     * @param publicUserId public user identifier from the verified access token
     * @param currentDeviceId public device identifier from the verified access token
     * @return current account profile
     */
    public IdentityAccountProfile getProfile(String publicUserId, String currentDeviceId) {
        Objects.requireNonNull(publicUserId, "publicUserId must not be null");
        IdentityUser user = identityUserRepository.findByPublicUserId(publicUserId.trim())
                .orElseThrow(() -> new AccountProfileException(
                        "IDENTITY_ACCOUNT_PROFILE_NOT_FOUND",
                        "Memento Med account profile was not found."
                ));
        return assembleProfile(user, currentDeviceId);
    }

    /**
     * Revises account-owned personal information and returns the refreshed profile.
     *
     * @param publicUserId public user identifier from the verified access token
     * @param currentDeviceId public device identifier from the verified access token
     * @param command validated profile update command
     * @return refreshed account profile
     */
    @Transactional
    public IdentityAccountProfile updateProfile(
            String publicUserId,
            String currentDeviceId,
            UpdateIdentityAccountProfileCommand command
    ) {
        Objects.requireNonNull(publicUserId, "publicUserId must not be null");
        Objects.requireNonNull(command, "command must not be null");
        IdentityUser user = identityUserRepository.findByPublicUserId(publicUserId.trim())
                .orElseThrow(() -> new AccountProfileException(
                        "IDENTITY_ACCOUNT_PROFILE_NOT_FOUND",
                        "Memento Med account profile was not found."
                ));
        if (!user.accountStatus().canIssueLoginTokens()) {
            throw new AccountProfileException(
                    "IDENTITY_ACCOUNT_DISABLED",
                    "Memento Med account profile cannot be updated."
            );
        }
        IdentityUser savedUser = identityUserRepository.save(user.changeDisplayName(command.displayName()));
        MedicalLearnerProfile learnerProfile = medicalLearnerProfileRepository.findByUserId(user.id())
                .map(existingProfile -> existingProfile.revise(
                        command.clinicalTrainingStage(),
                        command.primaryMedicalDepartment()
                ))
                .orElseGet(() -> MedicalLearnerProfile.register(
                        user.id(),
                        command.clinicalTrainingStage(),
                        command.primaryMedicalDepartment()
                ));
        medicalLearnerProfileRepository.save(learnerProfile);
        return assembleProfile(savedUser, currentDeviceId);
    }

    private IdentityAccountProfile assembleProfile(IdentityUser user, String currentDeviceId) {
        List<String> boundProviders = socialAccountRepository.findByUserId(user.id())
                .stream()
                .map(socialAccount -> socialAccount.provider().name())
                .distinct()
                .toList();
        boolean trustedDevice = currentDeviceId != null
                && identityDeviceRepository.findByPublicDeviceId(currentDeviceId)
                .filter(device -> device.userId().equals(user.id()))
                .map(IdentityDevice::canManageDevices)
                .orElse(false);
        MedicalLearnerProfile learnerProfile = medicalLearnerProfileRepository.findByUserId(user.id())
                .orElse(null);
        return new IdentityAccountProfile(
                user.publicUserId(),
                user.displayName(),
                user.avatarUrl(),
                user.accountStatus().name(),
                user.registrationProvider(),
                user.lastLoginAt(),
                phoneCredentialRepository.existsByUserId(user.id()),
                trustedDevice,
                boundProviders,
                learnerProfile == null ? null : learnerProfile.clinicalTrainingStage().code(),
                learnerProfile == null ? null : learnerProfile.primaryMedicalDepartment().code()
        );
    }
}
