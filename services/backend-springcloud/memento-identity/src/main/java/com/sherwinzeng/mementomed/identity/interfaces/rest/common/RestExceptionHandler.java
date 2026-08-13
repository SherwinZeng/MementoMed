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

    private HttpStatus resolveSocialLoginStatus(String code) {
        return switch (code) {
            case "ALIPAY_CONFIGURATION_MISSING", "ALIPAY_CONFIGURATION_INVALID", "ALIPAY_LOGIN_DISABLED" ->
                    HttpStatus.SERVICE_UNAVAILABLE;
            case "IDENTITY_PRIVACY_CONFIGURATION_MISSING", "IDENTITY_PRIVACY_CONFIGURATION_INVALID" ->
                    HttpStatus.SERVICE_UNAVAILABLE;
            case "LOCAL_IDENTITY_DISABLED" -> HttpStatus.FORBIDDEN;
            case "ALIPAY_AUTHORIZATION_FAILED", "ALIPAY_IDENTITY_MISSING" -> HttpStatus.UNAUTHORIZED;
            default -> HttpStatus.BAD_GATEWAY;
        };
    }
}
