package com.sherwinzeng.mementomed.admin.application.catalog;

/**
 * Indicates that an administration detail request targeted an unknown canonical medical term.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public class AdminMedicalTermNotFoundException extends RuntimeException {
    public AdminMedicalTermNotFoundException(long termId) {
        super("Canonical medical term " + termId + " was not found.");
    }
}
