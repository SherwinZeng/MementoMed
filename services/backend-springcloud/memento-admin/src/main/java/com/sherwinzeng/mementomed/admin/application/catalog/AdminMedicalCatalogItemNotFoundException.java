package com.sherwinzeng.mementomed.admin.application.catalog;

/**
 * Signals a missing canonical term, clinical context, or medical department mutation target.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class AdminMedicalCatalogItemNotFoundException extends RuntimeException {
    public AdminMedicalCatalogItemNotFoundException(String message) {
        super(message);
    }
}
