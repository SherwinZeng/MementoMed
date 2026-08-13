package com.sherwinzeng.mementomed.identity.interfaces.rest.common;

import java.util.stream.Collectors;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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
        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::formatFieldError)
                .collect(Collectors.joining("; "));
        return ApiResponse.failure("VALIDATION_ERROR", message);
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
        return ApiResponse.failure("VALIDATION_ERROR", ex.getMessage());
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
        return ApiResponse.failure("BAD_REQUEST", ex.getMessage());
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

    private String formatFieldError(FieldError fieldError) {
        return fieldError.getField() + " " + fieldError.getDefaultMessage();
    }

    private HttpStatus resolveSocialLoginStatus(String code) {
        return switch (code) {
            case "ALIPAY_CONFIGURATION_MISSING", "ALIPAY_CONFIGURATION_INVALID", "ALIPAY_LOGIN_DISABLED" ->
                    HttpStatus.SERVICE_UNAVAILABLE;
            case "LOCAL_IDENTITY_DISABLED" -> HttpStatus.FORBIDDEN;
            case "ALIPAY_AUTHORIZATION_FAILED", "ALIPAY_IDENTITY_MISSING" -> HttpStatus.UNAUTHORIZED;
            default -> HttpStatus.BAD_GATEWAY;
        };
    }
}
