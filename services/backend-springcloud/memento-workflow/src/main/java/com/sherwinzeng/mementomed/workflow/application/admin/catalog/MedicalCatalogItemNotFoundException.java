package com.sherwinzeng.mementomed.workflow.application.admin.catalog;

/**
 * Signals that an administration mutation targeted a missing catalog record.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class MedicalCatalogItemNotFoundException extends RuntimeException {
    public MedicalCatalogItemNotFoundException(String message) {
        super(message);
    }
}
