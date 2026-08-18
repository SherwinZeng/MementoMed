package com.sherwinzeng.mementomed.admin.interfaces.rest.common;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.sherwinzeng.mementomed.admin.application.catalog.AdminWorkflowUnavailableException;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalCatalogConflictException;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalCatalogItemNotFoundException;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermNotFoundException;
import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;
import com.sherwinzeng.mementomed.common.interfaces.rest.CommonRestExceptionSupport;
import com.sherwinzeng.mementomed.common.logging.MementoLogContext;

/**
 * Translates administration request and dependency failures into stable REST responses.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@RestControllerAdvice
public class AdminRestExceptionHandler {
    /**
     * Handles request parameter validation failures.
     *
     * @param exception validation exception
     * @return validation error response
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(ConstraintViolationException.class)
    public ApiResponse<Void> handleConstraintViolation(ConstraintViolationException exception) {
        return CommonRestExceptionSupport.constraintViolation(exception);
    }

    /**
     * Handles invalid application query input.
     *
     * @param exception invalid input exception
     * @return bad request response
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(IllegalArgumentException.class)
    public ApiResponse<Void> handleIllegalArgument(IllegalArgumentException exception) {
        return CommonRestExceptionSupport.illegalArgument(exception);
    }

    /**
     * Handles a canonical term detail request after the term was removed or never existed.
     *
     * @param exception missing canonical term exception
     * @return not-found response
     */
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(AdminMedicalTermNotFoundException.class)
    public ApiResponse<Void> handleMedicalTermNotFound(AdminMedicalTermNotFoundException exception) {
        return ApiResponse.failure("ADMIN_MEDICAL_TERM_NOT_FOUND", exception.getMessage());
    }

    /**
     * Handles a missing catalog target during an administration mutation.
     *
     * @param exception missing catalog target
     * @return not-found response
     */
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(AdminMedicalCatalogItemNotFoundException.class)
    public ApiResponse<Void> handleCatalogItemNotFound(AdminMedicalCatalogItemNotFoundException exception) {
        return ApiResponse.failure("ADMIN_MEDICAL_CATALOG_ITEM_NOT_FOUND", exception.getMessage());
    }

    /**
     * Handles canonical identity, department membership, and display-order conflicts.
     *
     * @param exception catalog conflict
     * @return conflict response
     */
    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(AdminMedicalCatalogConflictException.class)
    public ApiResponse<Void> handleCatalogConflict(AdminMedicalCatalogConflictException exception) {
        return ApiResponse.failure("ADMIN_MEDICAL_CATALOG_CONFLICT", exception.getMessage());
    }

    /**
     * Handles an unavailable internal Workflow dependency without leaking transport details.
     *
     * @param exception dependency exception
     * @return service unavailable response
     */
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    @ExceptionHandler(AdminWorkflowUnavailableException.class)
    public ApiResponse<Void> handleWorkflowUnavailable(AdminWorkflowUnavailableException exception) {
        log.error("{} Administration request failed because Workflow is unavailable.",
                MementoLogContext.LOG_TITLE, exception);
        return ApiResponse.failure("ADMIN_WORKFLOW_UNAVAILABLE", exception.getMessage());
    }
}
