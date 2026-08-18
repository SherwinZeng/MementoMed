package com.sherwinzeng.mementomed.workflow.application.admin.catalog;

/**
 * Signals a canonical identity, department membership, code, or display-order conflict.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class MedicalCatalogConflictException extends RuntimeException {
    public MedicalCatalogConflictException(String message) {
        super(message);
    }

    public MedicalCatalogConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
