package com.directagent.dsa.entity;

/**
 * Lifecycle statuses for bank loan applications.
 */
public enum ApplicationStatus {
    SUBMITTED,
    UNDER_REVIEW,
    DOCUMENT_PENDING,
    APPROVED,
    REJECTED,
    DISBURSED,
    CANCELLED
}
