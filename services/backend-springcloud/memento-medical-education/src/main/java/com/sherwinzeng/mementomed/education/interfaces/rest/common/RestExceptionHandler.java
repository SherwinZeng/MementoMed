package com.sherwinzeng.mementomed.education.interfaces.rest.common;

import java.util.stream.Collectors;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates validation and request errors into stable REST responses.
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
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
     * Handles validation failures from path variables or request parameters.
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

    private String formatFieldError(FieldError fieldError) {
        return fieldError.getField() + " " + fieldError.getDefaultMessage();
    }
}
