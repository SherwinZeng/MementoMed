package com.sherwinzeng.mementomed.identity.interfaces.rest.common;

import jakarta.validation.ConstraintViolationException;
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

/**
 * Translates identity validation and third-party login errors into stable REST responses.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@RestControllerAdvice
public class RestExceptionHandler {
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
        return ResponseEntity
                .status(resolveSocialLoginStatus(ex.code()))
                .body(ApiResponse.failure(ex.code(), ex.getMessage()));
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
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.failure(ex.code(), ex.getMessage()));
    }

    private HttpStatus resolveSocialLoginStatus(String code) {
        return switch (code) {
            case "ALIPAY_CONFIGURATION_MISSING", "ALIPAY_CONFIGURATION_INVALID", "ALIPAY_LOGIN_DISABLED" ->
                    HttpStatus.SERVICE_UNAVAILABLE;
            case "DEV_LOGIN_CONFIGURATION_INVALID" -> HttpStatus.SERVICE_UNAVAILABLE;
            case "PHONE_LOGIN_CONFIGURATION_INVALID", "PHONE_SMS_CONFIGURATION_INVALID" -> HttpStatus.SERVICE_UNAVAILABLE;
            case "IDENTITY_PRIVACY_CONFIGURATION_MISSING", "IDENTITY_PRIVACY_CONFIGURATION_INVALID" ->
                    HttpStatus.SERVICE_UNAVAILABLE;
            case "DEV_LOGIN_DISABLED", "PHONE_LOGIN_DISABLED", "LOCAL_IDENTITY_DISABLED" -> HttpStatus.FORBIDDEN;
            case "PHONE_SMS_SEND_TOO_FREQUENT" -> HttpStatus.TOO_MANY_REQUESTS;
            case "PHONE_NUMBER_INVALID", "PHONE_SMS_CODE_REQUIRED", "PHONE_SLIDE_VERIFICATION_REQUIRED" ->
                    HttpStatus.BAD_REQUEST;
            case "ALIPAY_AUTHORIZATION_FAILED", "ALIPAY_IDENTITY_MISSING" -> HttpStatus.UNAUTHORIZED;
            case "PHONE_SMS_CODE_INVALID" -> HttpStatus.UNAUTHORIZED;
            case "PHONE_SMS_SEND_FAILED" -> HttpStatus.BAD_GATEWAY;
            default -> HttpStatus.BAD_GATEWAY;
        };
    }
}
