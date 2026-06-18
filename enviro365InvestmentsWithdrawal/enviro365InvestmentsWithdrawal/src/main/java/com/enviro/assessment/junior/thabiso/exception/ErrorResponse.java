package com.enviro.assessment.junior.thabiso.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standard error response shape returned to the frontend
 * whenever an exception occurs.
 *
 * Example JSON output:
 * {
 *   "timestamp": "2026-06-12T14:00:00",
 *   "status": 400,
 *   "error": "Bad Request",
 *   "message": "Withdrawal amount exceeds 90% of balance",
 *   "validationErrors": null
 * }
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    private LocalDateTime timestamp;

    private int status;

    private String error;

    private String message;

    // Populated only for @Valid validation failures (field-level errors)
    private List<String> validationErrors;
}