package com.sherwinzeng.mementomed.common.interfaces.rest;

import java.util.stream.Collectors;

import jakarta.validation.ConstraintViolationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

/**
 * Shared helpers for translating framework validation failures into stable REST responses.
 *
 * <p>Service-specific exception mapping should remain in each bounded context. This support class
 * only handles generic request validation details.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class CommonRestExceptionSupport {
    private CommonRestExceptionSupport() {
    }

    /**
     * Converts request body validation failures into a standard API response.
     *
     * @param ex validation exception
     * @return failed API response
     */
    public static ApiResponse<Void> methodArgumentNotValid(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(CommonRestExceptionSupport::formatFieldError)
                .collect(Collectors.joining("; "));
        return ApiResponse.failure("VALIDATION_ERROR", message);
    }

    /**
     * Converts request parameter validation failures into a standard API response.
     *
     * @param ex validation exception
     * @return failed API response
     */
    public static ApiResponse<Void> constraintViolation(ConstraintViolationException ex) {
        return ApiResponse.failure("VALIDATION_ERROR", ex.getMessage());
    }

    /**
     * Converts invalid application input into a standard API response.
     *
     * @param ex invalid input exception
     * @return failed API response
     */
    public static ApiResponse<Void> illegalArgument(IllegalArgumentException ex) {
        return ApiResponse.failure("BAD_REQUEST", ex.getMessage());
    }

    private static String formatFieldError(FieldError fieldError) {
        return fieldError.getField() + " " + fieldError.getDefaultMessage();
    }
}
