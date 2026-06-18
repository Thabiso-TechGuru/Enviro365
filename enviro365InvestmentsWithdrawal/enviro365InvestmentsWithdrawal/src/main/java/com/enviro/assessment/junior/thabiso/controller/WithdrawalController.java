package com.enviro.assessment.junior.thabiso.controller;

import com.enviro.assessment.junior.thabiso.dto.WithdrawalNoticeDTO;
import com.enviro.assessment.junior.thabiso.dto.WithdrawalRequestDTO;
import com.enviro.assessment.junior.thabiso.service.WithdrawalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Withdrawal-related endpoints.
 *
 * Base path: /api/withdrawals
 *
 * Provides endpoints to:
 *   - Submit a new withdrawal notice (validated against business rules)
 *   - Retrieve withdrawal history for a specific product
 */
@RestController
@RequestMapping("/api/withdrawals")
@RequiredArgsConstructor
public class WithdrawalController {

    private final WithdrawalService withdrawalService;

    /**
     * POST /api/withdrawals
     *
     * Submits a new withdrawal request.
     *
     * The @Valid annotation triggers validation on WithdrawalRequestDTO
     * (e.g. amount must be > 0). If validation fails, Spring throws
     * MethodArgumentNotValidException, caught by GlobalExceptionHandler.
     *
     * Business rules (age, balance, 90% limit) are enforced inside
     * WithdrawalService - violations throw InvalidWithdrawalException.
     *
     * @param requestDTO the withdrawal request body (productId + amount)
     * @return 201 CREATED with the created WithdrawalNoticeDTO
     */
    @PostMapping
    public ResponseEntity<WithdrawalNoticeDTO> createWithdrawal(
            @Valid @RequestBody WithdrawalRequestDTO requestDTO) {

        WithdrawalNoticeDTO createdNotice = withdrawalService.createWithdrawal(requestDTO);
        return new ResponseEntity<>(createdNotice, HttpStatus.CREATED);
    }

    /**
     * GET /api/withdrawals/product/{productId}
     *
     * Retrieves the withdrawal history for a specific investment
     * product, ordered most recent first.
     *
     * Used by the frontend's Withdrawal History table.
     *
     * @param productId the investment product's database ID
     * @return 200 OK with a list of WithdrawalNoticeDTOs
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<WithdrawalNoticeDTO>> getWithdrawalHistory(
            @PathVariable Long productId) {

        List<WithdrawalNoticeDTO> history = withdrawalService.getWithdrawalHistory(productId);
        return ResponseEntity.ok(history);
    }
}