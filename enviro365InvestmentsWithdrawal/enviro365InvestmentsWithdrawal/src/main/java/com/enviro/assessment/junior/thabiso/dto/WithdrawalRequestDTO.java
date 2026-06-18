package com.enviro.assessment.junior.thabiso.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Data Transfer Object for incoming withdrawal requests.
 *
 * This is what the frontend sends to the backend when an
 * investor submits a withdrawal form.
 *
 * Validation annotations ensure bad data is rejected
 * before it even reaches the service layer.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawalRequestDTO {

    // Which product to withdraw from
    @NotNull(message = "Product ID is required")
    private Long productId;

    // How much to withdraw
    @NotNull(message = "Withdrawal amount is required")
    @DecimalMin(value = "0.01", message = "Withdrawal amount must be greater than zero")
    private BigDecimal amount;
}