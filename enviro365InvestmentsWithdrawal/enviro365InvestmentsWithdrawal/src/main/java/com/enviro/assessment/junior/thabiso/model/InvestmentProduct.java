package com.enviro.assessment.junior.thabiso.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Represents an investment product held by an investor.
 *
 * Product types:
 *   - RETIREMENT: withdrawal only allowed if investor age > 65
 *   - SAVINGS: withdrawal allowed at any age
 *
 * Maps to the INVESTMENT_PRODUCTS table in H2 database.
 */
@Entity
@Table(name = "investment_products")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvestmentProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Human-readable name e.g. "Retirement Annuity", "Tax-Free Savings"
    @Column(nullable = false)
    private String productName;

    // Determines which business rules apply on withdrawal
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductType productType;

    /**
     * Current balance of this product.
     * BigDecimal used for financial precision — never use
     * double or float for money calculations.
     * Business rules:
     *   - Withdrawal cannot exceed this balance
     *   - Withdrawal cannot exceed 90% of this balance
     */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal currentBalance;

    // Many products belong to one investor
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "investor_id", nullable = false)
    private Investor investor;

    // One product can have many withdrawal notices over time
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<WithdrawalNotice> withdrawalNotices;
}