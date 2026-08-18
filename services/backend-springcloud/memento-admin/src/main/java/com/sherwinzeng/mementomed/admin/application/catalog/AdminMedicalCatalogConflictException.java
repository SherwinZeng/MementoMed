package com.sherwinzeng.mementomed.admin.application.catalog;

/**
 * Signals an administration catalog uniqueness or membership conflict.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class AdminMedicalCatalogConflictException extends RuntimeException {
    public AdminMedicalCatalogConflictException(String message) {
        super(message);
    }
}
