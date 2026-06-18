package com.enviro.assessment.junior.thabiso.dto;

import com.enviro.assessment.junior.thabiso.model.WithdrawalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for WithdrawalNotice.
 *
 * Returned to the frontend after a withdrawal is submitted
 * or when fetching withdrawal history.
 * Contains enough info to populate the history table in the UI.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawalNoticeDTO {

    private Long id;

    // Amount that was requested
    private BigDecimal amount;

    // PENDING, APPROVED or REJECTED
    private WithdrawalStatus status;

    // When the withdrawal was submitted
    private LocalDateTime createdAt;

    // Rejection reason or any relevant note
    private String note;

    // Which product this withdrawal belongs to
    private Long productId;

    private String productName;
}