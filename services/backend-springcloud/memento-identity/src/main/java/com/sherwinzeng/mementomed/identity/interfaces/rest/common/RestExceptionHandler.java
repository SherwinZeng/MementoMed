package com.sherwinzeng.mementomed.identity.interfaces.rest.common;

import jakarta.validation.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;
import com.sherwinzeng.mementomed.common.interfaces.rest.CommonRestExceptionSupport;
import com.sherwinzeng.mementomed.identity.application.account.AccountProfileException;
import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.application.auth.session.TokenRefreshException;
import com.sherwinzeng.mementomed.identity.application.device.IdentityDeviceException;
import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;

/**
 * Translates identity validation and third-party login errors into stable REST responses.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@RestControllerAdvice
public class RestExceptionHandler {
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public RestExceptionHandler(MessageLocalizer messageLocalizer) {
        this.messageLocalizer = messageLocalizer;
    }

    /**
     * Handles bean validation failures from request bodies.
     *
     * @param ex validation exception
     * @return failed API response
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        return CommonRestExceptionSupport.methodArgumentNotValid(ex);
    }

    /**
     * Handles validation failures from request parameters or path variables.
     *
     * @param ex validation exception
     * @return failed API response
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(ConstraintViolationException.class)
    public ApiResponse<Void> handleConstraintViolation(ConstraintViolationException ex) {
        return CommonRestExceptionSupport.constraintViolation(ex);
    }

    /**
     * Handles invalid domain or application-layer input.
     *
     * @param ex invalid input exception
     * @return failed API response
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(IllegalArgumentException.class)
    public ApiResponse<Void> handleIllegalArgument(IllegalArgumentException ex) {
        return CommonRestExceptionSupport.illegalArgument(ex);
    }

    /**
     * Handles failures returned by Alipay or other third-party login providers.
     *
     * @param ex social login exception
     * @return failed API response
     */
    @ExceptionHandler(SocialLoginException.class)
    public ResponseEntity<ApiResponse<Void>> handleSocialLogin(SocialLoginException ex) {
        String message = ex.messageKey() == null
                ? ex.getMessage()
                : messageLocalizer.resolve(ex.messageKey());
        return ResponseEntity
            .status(resolveSocialLoginStatus(ex.code()))
            .body(ApiResponse.failure(ex.code(), message));
    }

    /**
     * Handles failures from current account profile queries.
     *
     * @param ex account profile exception
     * @return failed API response
     */
    @ExceptionHandler(AccountProfileException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccountProfile(AccountProfileException ex) {
        return ResponseEntity
            .status(resolveAccountProfileStatus(ex.code()))
            .body(ApiResponse.failure(ex.code(), ex.getMessage()));
    }

    /**
     * Handles expired, replayed, or otherwise invalid refresh tokens.
     *
     * @param ex refresh token application exception
     * @return localized refresh rejection response
     */
    @ExceptionHandler(TokenRefreshException.class)
    public ResponseEntity<ApiResponse<Void>> handleTokenRefresh(TokenRefreshException ex) {
        return ResponseEntity
                .status(resolveTokenRefreshStatus(ex.code()))
                .body(ApiResponse.failure(ex.code(), messageLocalizer.resolve(ex.messageKey())));
    }

    /** Handles trusted-device verification and remote revocation failures. */
    @ExceptionHandler(IdentityDeviceException.class)
    public ResponseEntity<ApiResponse<Void>> handleIdentityDevice(IdentityDeviceException ex) {
        return ResponseEntity
                .status(resolveIdentityDeviceStatus(ex.code()))
                .body(ApiResponse.failure(ex.code(), messageLocalizer.resolve(ex.messageKey())));
    }

    private HttpStatus resolveIdentityDeviceStatus(String code) {
        return switch (code) {
            case "DEVICE_NOT_FOUND", "IDENTITY_ACCOUNT_PROFILE_NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "DEVICE_TRUST_REQUIRED", "ACCOUNT_PHONE_NOT_BOUND", "ACCOUNT_PHONE_NOT_VERIFIED",
                 "IDENTITY_ACCOUNT_DISABLED" -> HttpStatus.FORBIDDEN;
            case "DEVICE_SMS_SEND_TOO_FREQUENT" -> HttpStatus.TOO_MANY_REQUESTS;
            case "CURRENT_DEVICE_REVOKE_FORBIDDEN", "DEVICE_ALREADY_TRUSTED" -> HttpStatus.CONFLICT;
            default -> HttpStatus.BAD_REQUEST;
        };
    }

    private HttpStatus resolveTokenRefreshStatus(String code) {
        return switch (code) {
            case "REFRESH_TOKEN_REQUIRED" -> HttpStatus.BAD_REQUEST;
            case "IDENTITY_ACCOUNT_DISABLED", "ADMIN_REFRESH_GATEWAY_REQUIRED" -> HttpStatus.FORBIDDEN;
            default -> HttpStatus.UNAUTHORIZED;
        };
    }

    private HttpStatus resolveAccountProfileStatus(String code) {
        return switch (code) {
            case "IDENTITY_ACCOUNT_PROFILE_NOT_FOUND" -> HttpStatus.NOT_FOUND;
            case "IDENTITY_ACCOUNT_DISABLED" -> HttpStatus.FORBIDDEN;
            case "IDENTITY_AVATAR_FILE_REQUIRED", "IDENTITY_AVATAR_TOO_LARGE",
                 "IDENTITY_AVATAR_FORMAT_UNSUPPORTED" -> HttpStatus.BAD_REQUEST;
            case "IDENTITY_AVATAR_STORAGE_UNAVAILABLE" -> HttpStatus.SERVICE_UNAVAILABLE;
            case "IDENTITY_AVATAR_READ_FAILED", "IDENTITY_AVATAR_UPLOAD_FAILED" -> HttpStatus.BAD_GATEWAY;
            default -> HttpStatus.BAD_REQUEST;
        };
    }

    private HttpStatus resolveSocialLoginStatus(String code) {
        return switch (code) {
            case "ALIPAY_CONFIGURATION_MISSING", "ALIPAY_CONFIGURATION_INVALID", "ALIPAY_LOGIN_DISABLED" ->
                HttpStatus.SERVICE_UNAVAILABLE;
            case "APPLE_CONFIGURATION_MISSING", "APPLE_CONFIGURATION_INVALID", "APPLE_LOGIN_DISABLED" ->
                HttpStatus.SERVICE_UNAVAILABLE;
            case "DEV_LOGIN_CONFIGURATION_INVALID" -> HttpStatus.SERVICE_UNAVAILABLE;
            case "PHONE_LOGIN_CONFIGURATION_INVALID", "PHONE_SMS_CONFIGURATION_INVALID" ->
                HttpStatus.SERVICE_UNAVAILABLE;
            case "IDENTITY_PRIVACY_CONFIGURATION_MISSING", "IDENTITY_PRIVACY_CONFIGURATION_INVALID" ->
                HttpStatus.SERVICE_UNAVAILABLE;
            case "DEV_LOGIN_DISABLED", "PHONE_LOGIN_DISABLED", "LOCAL_IDENTITY_DISABLED" -> HttpStatus.FORBIDDEN;
            case "PHONE_SMS_SEND_TOO_FREQUENT" -> HttpStatus.TOO_MANY_REQUESTS;
            case "PHONE_NUMBER_INVALID", "PHONE_SMS_CODE_REQUIRED", "PHONE_SLIDE_VERIFICATION_REQUIRED" ->
                HttpStatus.BAD_REQUEST;
            case "SOCIAL_BINDING_TICKET_REQUIRED", "ACCOUNT_SOCIAL_BINDING_TICKET_REQUIRED" -> HttpStatus.BAD_REQUEST;
            case "ALIPAY_AUTHORIZATION_FAILED", "ALIPAY_IDENTITY_MISSING" -> HttpStatus.UNAUTHORIZED;
            case "APPLE_AUTHORIZATION_INVALID", "APPLE_IDENTITY_MISSING", "APPLE_NONCE_INVALID" ->
                HttpStatus.UNAUTHORIZED;
            case "APPLE_GATEWAY_UNAVAILABLE" -> HttpStatus.BAD_GATEWAY;
            case "PHONE_SMS_CODE_INVALID", "SOCIAL_BINDING_TICKET_INVALID" -> HttpStatus.UNAUTHORIZED;
            case "ACCOUNT_PHONE_SMS_CODE_INVALID", "ACCOUNT_SOCIAL_BINDING_TICKET_INVALID",
                 "ACCOUNT_PHONE_VERIFICATION_FAILED" -> HttpStatus.BAD_REQUEST;
            case "ACCOUNT_MERGE_REQUIRED", "SOCIAL_ACCOUNT_CONFLICT" -> HttpStatus.CONFLICT;
            case "ACCOUNT_PHONE_NOT_BOUND", "SOCIAL_PROVIDER_AUTHORIZATION_UNAVAILABLE" -> HttpStatus.FORBIDDEN;
            case "PHONE_VERIFICATION_PURPOSE_UNAVAILABLE" -> HttpStatus.FORBIDDEN;
            case "PHONE_SMS_SEND_FAILED" -> HttpStatus.BAD_GATEWAY;
            default -> HttpStatus.BAD_GATEWAY;
        };
    }
}
