package com.sherwinzeng.mementomed.identity.interfaces.rest.account.device;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;
import com.sherwinzeng.mementomed.identity.application.device.DeviceTrustSmsCodeResult;
import com.sherwinzeng.mementomed.identity.application.device.IdentityDeviceManagementApplicationService;
import com.sherwinzeng.mementomed.identity.application.device.IdentityDeviceRevocationResult;
import com.sherwinzeng.mementomed.identity.application.device.IdentityDeviceView;

/**
 * Authenticated REST APIs for trusted-device management.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@RestController
@RequestMapping("/api/v1/identity/account/devices")
@Tag(name = "Identity Devices", description = "Trusted-device and remote logout APIs")
public class IdentityDeviceController {
    private final IdentityDeviceManagementApplicationService deviceManagementService;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public IdentityDeviceController(
            IdentityDeviceManagementApplicationService deviceManagementService,
            MessageLocalizer messageLocalizer
    ) {
        this.deviceManagementService = deviceManagementService;
        this.messageLocalizer = messageLocalizer;
    }

    /** Lists active account devices when the caller is already trusted. */
    @GetMapping
    @Operation(
            summary = "List account login devices",
            description = "Only the trusted current device can read active account devices."
    )
    public ApiResponse<List<IdentityDeviceResponse>> list(@AuthenticationPrincipal Jwt jwt) {
        List<IdentityDeviceView> devices = deviceManagementService.listDevices(
                jwt.getSubject(),
                currentDeviceId(jwt)
        );
        return ApiResponse.success(
                devices.stream().map(IdentityDeviceResponse::from).toList(),
                messageLocalizer.resolve("identity.device.list.success")
        );
    }

    /** Sends verification to the account's current bound phone. */
    @PostMapping("/current/trust/sms-code")
    @Operation(
            summary = "Send current-device trust verification",
            description = "Sends template 100005 after the randomized slide challenge succeeds."
    )
    public ApiResponse<DeviceTrustSmsCodeResponse> sendTrustCode(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody DeviceTrustSmsCodeRequest request
    ) {
        DeviceTrustSmsCodeResult result = deviceManagementService.sendTrustVerificationCode(
                jwt.getSubject(),
                currentDeviceId(jwt),
                request.slideVerified()
        );
        return ApiResponse.success(
                DeviceTrustSmsCodeResponse.from(result),
                messageLocalizer.resolve("identity.device.sms.sent")
        );
    }

    /** Trusts the current device after verified-phone ownership confirmation. */
    @PostMapping("/current/trust")
    @Operation(
            summary = "Trust current device",
            description = "Consumes the current-phone SMS code and grants trusted-device status."
    )
    public ApiResponse<IdentityDeviceResponse> trustCurrent(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody DeviceTrustConfirmRequest request
    ) {
        IdentityDeviceView device = deviceManagementService.trustCurrentDevice(
                jwt.getSubject(),
                currentDeviceId(jwt),
                request.verificationCode()
        );
        return ApiResponse.success(
                IdentityDeviceResponse.from(device),
                messageLocalizer.resolve("identity.device.trust.success")
        );
    }

    /** Lets the trusted current device remotely sign another device out. */
    @DeleteMapping("/{deviceId}")
    @Operation(
            summary = "Sign another device out",
            description = "Revokes the target device and invalidates its active access and refresh sessions."
    )
    public ApiResponse<IdentityDeviceRevocationResponse> revoke(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String deviceId
    ) {
        IdentityDeviceRevocationResult result = deviceManagementService.revokeDevice(
                jwt.getSubject(),
                currentDeviceId(jwt),
                deviceId
        );
        return ApiResponse.success(
                IdentityDeviceRevocationResponse.from(result),
                messageLocalizer.resolve("identity.device.revoke.success")
        );
    }

    private String currentDeviceId(Jwt jwt) {
        return jwt.getClaimAsString("device_id");
    }
}
