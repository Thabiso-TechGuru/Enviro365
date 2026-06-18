package com.enviro.assessment.junior.thabiso.controller;

import com.enviro.assessment.junior.thabiso.dto.InvestorDTO;
import com.enviro.assessment.junior.thabiso.service.InvestorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Investor-related endpoints.
 *
 * Base path: /api/investors
 *
 * Provides endpoints to:
 *   - Retrieve a single investor's portfolio
 *   - Retrieve all investors (admin/testing use)
 */
@RestController
@RequestMapping("/api/investors")
@RequiredArgsConstructor
public class InvestorController {

    private final InvestorService investorService;

    /**
     * GET /api/investors/{id}
     *
     * Retrieves a single investor's details and full portfolio
     * (list of investment products with current balances).
     *
     * Used by the frontend's Portfolio Dashboard.
     *
     * @param id the investor's database ID
     * @return 200 OK with InvestorDTO, or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<InvestorDTO> getInvestorById(@PathVariable Long id) {
        InvestorDTO investor = investorService.getInvestorById(id);
        return ResponseEntity.ok(investor);
    }

    /**
     * GET /api/investors
     *
     * Retrieves all investors in the system.
     * Useful for testing and for an investor-selection dropdown
     * if the frontend supports multiple investors.
     *
     * @return 200 OK with a list of InvestorDTOs
     */
    @GetMapping
    public ResponseEntity<List<InvestorDTO>> getAllInvestors() {
        List<InvestorDTO> investors = investorService.getAllInvestors();
        return ResponseEntity.ok(investors);
    }
}