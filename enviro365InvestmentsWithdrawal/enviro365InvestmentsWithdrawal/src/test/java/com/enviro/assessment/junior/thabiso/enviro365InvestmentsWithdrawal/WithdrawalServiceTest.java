package com.enviro.assessment.junior.thabiso.enviro365InvestmentsWithdrawal;

import com.enviro.assessment.junior.thabiso.dto.WithdrawalNoticeDTO;
import com.enviro.assessment.junior.thabiso.dto.WithdrawalRequestDTO;
import com.enviro.assessment.junior.thabiso.exception.InvalidWithdrawalException;
import com.enviro.assessment.junior.thabiso.exception.ResourceNotFoundException;
import com.enviro.assessment.junior.thabiso.model.Investor;
import com.enviro.assessment.junior.thabiso.model.InvestmentProduct;
import com.enviro.assessment.junior.thabiso.model.ProductType;
import com.enviro.assessment.junior.thabiso.repository.InvestmentProductRepository;
import com.enviro.assessment.junior.thabiso.repository.WithdrawalNoticeRepository;
import com.enviro.assessment.junior.thabiso.service.WithdrawalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for WithdrawalService.
 *
 * Focuses on the THREE core business rules:
 *   1. Retirement withdrawals only allowed if investor age > 65
 *   2. Withdrawal must not exceed current balance
 *   3. Withdrawal must not exceed 90% of current balance
 *
 * Uses Mockito to mock repositories - we test the SERVICE LOGIC
 * in isolation, without needing a real database.
 */
@ExtendWith(MockitoExtension.class)
class WithdrawalServiceTest {

    @Mock
    private InvestmentProductRepository productRepository;

    @Mock
    private WithdrawalNoticeRepository withdrawalNoticeRepository;

    @InjectMocks
    private WithdrawalService withdrawalService;

    private Investor youngInvestor;
    private Investor oldInvestor;
    private InvestmentProduct retirementProductYoung;
    private InvestmentProduct retirementProductOld;
    private InvestmentProduct savingsProduct;

    /**
     * Runs before each test - sets up fresh test data
     * so tests don't interfere with each other.
     */
    @BeforeEach
    void setUp() {

        youngInvestor = Investor.builder()
                .id(1L)
                .firstName("Lerato")
                .lastName("Dlamini")
                .age(33)
                .build();

        oldInvestor = Investor.builder()
                .id(2L)
                .firstName("Thabo")
                .lastName("Nkosi")
                .age(70)
                .build();

        retirementProductYoung = InvestmentProduct.builder()
                .id(1L)
                .productName("Retirement Annuity")
                .productType(ProductType.RETIREMENT)
                .currentBalance(new BigDecimal("250000.00"))
                .investor(youngInvestor)
                .build();

        retirementProductOld = InvestmentProduct.builder()
                .id(2L)
                .productName("Retirement Annuity")
                .productType(ProductType.RETIREMENT)
                .currentBalance(new BigDecimal("500000.00"))
                .investor(oldInvestor)
                .build();

        savingsProduct = InvestmentProduct.builder()
                .id(3L)
                .productName("Tax-Free Savings")
                .productType(ProductType.SAVINGS)
                .currentBalance(new BigDecimal("100000.00"))
                .investor(youngInvestor)
                .build();
    }

    // ===== RULE 1: Retirement age restriction =====

    @Test
    void createWithdrawal_retirementProduct_investorUnder65_throwsException() {

        WithdrawalRequestDTO request = WithdrawalRequestDTO.builder()
                .productId(1L)
                .amount(new BigDecimal("1000.00"))
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(retirementProductYoung));

        InvalidWithdrawalException exception = assertThrows(
                InvalidWithdrawalException.class,
                () -> withdrawalService.createWithdrawal(request)
        );

        assertTrue(exception.getMessage().contains("65"));

        // Verify the withdrawal was NEVER saved - rule failed before persistence
        verify(withdrawalNoticeRepository, never()).save(any());
    }

    @Test
    void createWithdrawal_retirementProduct_investorOver65_succeeds() {

        WithdrawalRequestDTO request = WithdrawalRequestDTO.builder()
                .productId(2L)
                .amount(new BigDecimal("10000.00"))
                .build();

        when(productRepository.findById(2L)).thenReturn(Optional.of(retirementProductOld));
        when(withdrawalNoticeRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        WithdrawalNoticeDTO result = withdrawalService.createWithdrawal(request);

        assertNotNull(result);
        assertEquals(new BigDecimal("10000.00"), result.getAmount());

        // Verify balance was correctly deducted: 500000 - 10000 = 490000
        assertEquals(new BigDecimal("490000.00"), retirementProductOld.getCurrentBalance());
    }

    @Test
    void createWithdrawal_savingsProduct_anyAge_succeeds() {

        WithdrawalRequestDTO request = WithdrawalRequestDTO.builder()
                .productId(3L)
                .amount(new BigDecimal("5000.00"))
                .build();

        when(productRepository.findById(3L)).thenReturn(Optional.of(savingsProduct));
        when(withdrawalNoticeRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Savings product - investor is only 33, but rule doesn't apply to SAVINGS
        WithdrawalNoticeDTO result = withdrawalService.createWithdrawal(request);

        assertNotNull(result);
        assertEquals(new BigDecimal("5000.00"), result.getAmount());
    }

    // ===== RULE 2: Withdrawal cannot exceed current balance =====

    @Test
    void createWithdrawal_amountExceedsBalance_throwsException() {

        WithdrawalRequestDTO request = WithdrawalRequestDTO.builder()
                .productId(3L)
                .amount(new BigDecimal("150000.00")) // balance is only 100000
                .build();

        when(productRepository.findById(3L)).thenReturn(Optional.of(savingsProduct));

        InvalidWithdrawalException exception = assertThrows(
                InvalidWithdrawalException.class,
                () -> withdrawalService.createWithdrawal(request)
        );

        assertTrue(exception.getMessage().contains("exceeds the current balance"));
        verify(withdrawalNoticeRepository, never()).save(any());
    }

    // ===== RULE 3: Withdrawal cannot exceed 90% of balance =====

    @Test
    void createWithdrawal_amountExceeds90Percent_throwsException() {

        // Balance is 100000, 90% = 90000. Request 95000 - within balance but over 90%
        WithdrawalRequestDTO request = WithdrawalRequestDTO.builder()
                .productId(3L)
                .amount(new BigDecimal("95000.00"))
                .build();

        when(productRepository.findById(3L)).thenReturn(Optional.of(savingsProduct));

        InvalidWithdrawalException exception = assertThrows(
                InvalidWithdrawalException.class,
                () -> withdrawalService.createWithdrawal(request)
        );

        assertTrue(exception.getMessage().contains("90%"));
        verify(withdrawalNoticeRepository, never()).save(any());
    }

    @Test
    void createWithdrawal_amountExactly90Percent_succeeds() {

        // Balance is 100000, 90% = 90000 exactly - should be allowed (boundary test)
        WithdrawalRequestDTO request = WithdrawalRequestDTO.builder()
                .productId(3L)
                .amount(new BigDecimal("90000.00"))
                .build();

        when(productRepository.findById(3L)).thenReturn(Optional.of(savingsProduct));
        when(withdrawalNoticeRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        WithdrawalNoticeDTO result = withdrawalService.createWithdrawal(request);

        assertNotNull(result);
        assertEquals(new BigDecimal("90000.00"), result.getAmount());
    }

    // ===== Resource not found =====

    @Test
    void createWithdrawal_productNotFound_throwsResourceNotFoundException() {

        WithdrawalRequestDTO request = WithdrawalRequestDTO.builder()
                .productId(999L)
                .amount(new BigDecimal("1000.00"))
                .build();

        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> withdrawalService.createWithdrawal(request)
        );
    }

    // ===== Withdrawal history =====

    @Test
    void getWithdrawalHistory_productExists_returnsHistory() {

        when(productRepository.existsById(3L)).thenReturn(true);
        when(withdrawalNoticeRepository.findByProductIdOrderByCreatedAtDesc(3L))
                .thenReturn(java.util.List.of());

        var history = withdrawalService.getWithdrawalHistory(3L);

        assertNotNull(history);
        assertTrue(history.isEmpty());
    }

    @Test
    void getWithdrawalHistory_productDoesNotExist_throwsResourceNotFoundException() {

        when(productRepository.existsById(999L)).thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> withdrawalService.getWithdrawalHistory(999L)
        );
    }
}