package com.enviro.assessment.junior.thabiso.service;

import com.enviro.assessment.junior.thabiso.dto.WithdrawalNoticeDTO;
import com.enviro.assessment.junior.thabiso.dto.WithdrawalRequestDTO;
import com.enviro.assessment.junior.thabiso.exception.InvalidWithdrawalException;
import com.enviro.assessment.junior.thabiso.exception.ResourceNotFoundException;
import com.enviro.assessment.junior.thabiso.model.*;
import com.enviro.assessment.junior.thabiso.repository.InvestmentProductRepository;
import com.enviro.assessment.junior.thabiso.repository.WithdrawalNoticeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service layer for Withdrawal-related operations.
 *
 * This class enforces the THREE core business rules
 * defined in the assessment specification:
 *
 *   1. Retirement withdrawals only allowed if investor age > 65
 *   2. Withdrawal amount must not exceed the current balance
 *   3. Withdrawal amount must not exceed 90% of the current balance
 *
 * Any rule violation throws an InvalidWithdrawalException,
 * which is caught by GlobalExceptionHandler and returned
 * as a clean 400 Bad Request with an explanatory message.
 */
@Service
@RequiredArgsConstructor
public class WithdrawalService {

    private final InvestmentProductRepository productRepository;
    private final WithdrawalNoticeRepository withdrawalNoticeRepository;

    // Used in Rule 3 - withdrawal cannot exceed this percentage of balance
    private static final BigDecimal MAX_WITHDRAWAL_PERCENTAGE = BigDecimal.valueOf(0.90);

    // Used in Rule 1 - minimum age for retirement product withdrawals
    private static final int RETIREMENT_MINIMUM_AGE = 65;

    /**
     * Creates a new withdrawal notice after validating all
     * business rules. If approved, deducts the amount from
     * the product's current balance.
     *
     * @param requestDTO contains the productId and requested amount
     * @return WithdrawalNoticeDTO representing the created withdrawal
     * @throws ResourceNotFoundException if the product doesn't exist
     * @throws InvalidWithdrawalException if any business rule is violated
     */
    @Transactional
    public WithdrawalNoticeDTO createWithdrawal(WithdrawalRequestDTO requestDTO) {

        InvestmentProduct product = productRepository.findById(requestDTO.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Investment product not found with id: " + requestDTO.getProductId()
                ));

        BigDecimal requestedAmount = requestDTO.getAmount();

        // Run all business rule validations - throws if any rule fails
        validateWithdrawal(product, requestedAmount);

        // All rules passed - deduct from balance
        BigDecimal newBalance = product.getCurrentBalance().subtract(requestedAmount);
        product.setCurrentBalance(newBalance);
        productRepository.save(product);

        // Create and save the withdrawal notice as APPROVED
        WithdrawalNotice notice = WithdrawalNotice.builder()
                .amount(requestedAmount)
                .status(WithdrawalStatus.APPROVED)
                .createdAt(LocalDateTime.now())
                .note("Withdrawal approved successfully")
                .product(product)
                .build();

        WithdrawalNotice savedNotice = withdrawalNoticeRepository.save(notice);

        return mapToDTO(savedNotice);
    }

    /**
     * Validates a withdrawal request against all three business rules.
     * Each rule is checked independently with a specific error message
     * so the investor knows exactly why their request was rejected.
     */
    private void validateWithdrawal(InvestmentProduct product, BigDecimal requestedAmount) {

        // ===== RULE 1: Retirement withdrawals only if age > 65 =====
        if (product.getProductType() == ProductType.RETIREMENT) {
            int investorAge = product.getInvestor().getAge();

            if (investorAge <= RETIREMENT_MINIMUM_AGE) {
                throw new InvalidWithdrawalException(
                        "Retirement withdrawals are only permitted for investors over the age of "
                                + RETIREMENT_MINIMUM_AGE + ". Current age: " + investorAge
                );
            }
        }

        // ===== RULE 2: Withdrawal must not exceed current balance =====
        BigDecimal currentBalance = product.getCurrentBalance();

        if (requestedAmount.compareTo(currentBalance) > 0) {
            throw new InvalidWithdrawalException(
                    "Withdrawal amount of " + requestedAmount
                            + " exceeds the current balance of " + currentBalance
            );
        }

        // ===== RULE 3: Withdrawal must not exceed 90% of balance =====
        BigDecimal maxAllowedAmount = currentBalance
                .multiply(MAX_WITHDRAWAL_PERCENTAGE)
                .setScale(2, RoundingMode.DOWN);

        if (requestedAmount.compareTo(maxAllowedAmount) > 0) {
            throw new InvalidWithdrawalException(
                    "Withdrawal amount of " + requestedAmount
                            + " exceeds the maximum allowed withdrawal of " + maxAllowedAmount
                            + " (90% of current balance)"
            );
        }
    }

    /**
     * Retrieves the withdrawal history for a specific investment
     * product, ordered most recent first.
     * Used to populate the Withdrawal History table in the UI.
     */
    public List<WithdrawalNoticeDTO> getWithdrawalHistory(Long productId) {

        // Confirm the product exists before fetching its history
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException(
                    "Investment product not found with id: " + productId
            );
        }

        return withdrawalNoticeRepository.findByProductIdOrderByCreatedAtDesc(productId)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    /**
     * Converts a WithdrawalNotice entity into a DTO for the frontend.
     */
    private WithdrawalNoticeDTO mapToDTO(WithdrawalNotice notice) {
        return WithdrawalNoticeDTO.builder()
                .id(notice.getId())
                .amount(notice.getAmount())
                .status(notice.getStatus())
                .createdAt(notice.getCreatedAt())
                .note(notice.getNote())
                .productId(notice.getProduct().getId())
                .productName(notice.getProduct().getProductName())
                .build();
    }
}