package com.sherwinzeng.mementomed.education.interfaces.rest.common;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;
import com.sherwinzeng.mementomed.common.interfaces.rest.CommonRestExceptionSupport;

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
}
