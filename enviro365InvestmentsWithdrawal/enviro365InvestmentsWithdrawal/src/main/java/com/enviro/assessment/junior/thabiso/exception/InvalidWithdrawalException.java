package com.enviro.assessment.junior.thabiso.exception;

/**
 * Thrown when a withdrawal request violates one of the
 * business rules:
 *   - Retirement withdrawal requested but investor age <= 65
 *   - Amount exceeds current balance
 *   - Amount exceeds 90% of current balance
 *
 * Results in a 400 BAD REQUEST response via GlobalExceptionHandler,
 * with a clear message explaining which rule was violated.
 */
public class InvalidWithdrawalException extends RuntimeException {

    public InvalidWithdrawalException(String message) {
        super(message);
    }
}