package com.enviro.assessment.junior.thabiso.model;

/**
 * Represents the possible states of a withdrawal notice.
 * PENDING: submitted but not yet processed
 * APPROVED: passed all validation rules
 * REJECTED: failed one or more business rules
 */
public enum WithdrawalStatus {
    PENDING,
    APPROVED,
    REJECTED
}