package com.sherwinzeng.mementomed.education.interfaces.rest.common;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;
import com.sherwinzeng.mementomed.common.interfaces.rest.CommonRestExceptionSupport;
import com.sherwinzeng.mementomed.education.application.common.EducationConflictException;
import com.sherwinzeng.mementomed.education.application.common.EducationNotFoundException;

/**
 * Translates validation and request errors into stable REST responses.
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
     * Handles validation failures from path variables or request parameters.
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

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(UnauthenticatedLearnerException.class)
    public ApiResponse<Void> handleUnauthenticatedLearner(UnauthenticatedLearnerException ex) {
        return ApiResponse.failure("AUTHENTICATION_REQUIRED", ex.getMessage());
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(EducationNotFoundException.class)
    public ApiResponse<Void> handleEducationNotFound(EducationNotFoundException ex) {
        return ApiResponse.failure("EDUCATION_RESOURCE_NOT_FOUND", ex.getMessage());
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(EducationConflictException.class)
    public ApiResponse<Void> handleEducationConflict(EducationConflictException ex) {
        return ApiResponse.failure("EDUCATION_STATE_CONFLICT", ex.getMessage());
    }
}
