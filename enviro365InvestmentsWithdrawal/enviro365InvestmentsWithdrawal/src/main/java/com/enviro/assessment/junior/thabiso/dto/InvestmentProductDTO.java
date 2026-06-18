package com.enviro.assessment.junior.thabiso.dto;

import com.enviro.assessment.junior.thabiso.model.ProductType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Data Transfer Object for InvestmentProduct.
 *
 * Carries product information to the frontend
 * including current balance and product type.
 * Used to populate the portfolio dashboard.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvestmentProductDTO {

    private Long id;

    private String productName;

    // RETIREMENT or SAVINGS
    private ProductType productType;

    // Current available balance
    private BigDecimal currentBalance;

    // Calculated field: 90% of currentBalance
    // Tells the frontend the maximum withdrawal allowed
    private BigDecimal maximumWithdrawalAmount;
}