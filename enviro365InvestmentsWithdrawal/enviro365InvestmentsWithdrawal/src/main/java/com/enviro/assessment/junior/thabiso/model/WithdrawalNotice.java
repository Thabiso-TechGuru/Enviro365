package com.enviro.assessment.junior.thabiso.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a withdrawal notice submitted by an investor.
 *
 * Each notice records:
 *   - The amount requested
 *   - The current status (PENDING, APPROVED, REJECTED)
 *   - When it was submitted
 *   - An optional note (e.g. reason for rejection)
 *
 * Maps to the WITHDRAWAL_NOTICES table in H2 database.
 */
@Entity
@Table(name = "withdrawal_notices")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WithdrawalNotice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The amount the investor wants to withdraw.
     * Validated against these business rules:
     *   1. Must not exceed current product balance
     *   2. Must not exceed 90% of current product balance
     *   3. If product type is RETIREMENT, investor must be > 65
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    // Current state of this withdrawal request
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WithdrawalStatus status;

    // Automatically set when withdrawal is submitted
    @Column(nullable = false)
    private LocalDateTime createdAt;

    /**
     * Optional note attached to this withdrawal.
     * Used to explain rejection reasons to the investor
     * e.g. "Amount exceeds 90% of available balance"
     */
    private String note;

    // Links this withdrawal to a specific investment product
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private InvestmentProduct product;
}