package com.enviro.assessment.junior.thabiso.service;

import com.enviro.assessment.junior.thabiso.dto.InvestmentProductDTO;
import com.enviro.assessment.junior.thabiso.dto.InvestorDTO;
import com.enviro.assessment.junior.thabiso.exception.ResourceNotFoundException;
import com.enviro.assessment.junior.thabiso.model.Investor;
import com.enviro.assessment.junior.thabiso.model.InvestmentProduct;
import com.enviro.assessment.junior.thabiso.repository.InvestorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Service layer for Investor-related operations.
 *
 * Responsible for:
 *   - Retrieving investor details
 *   - Retrieving an investor's portfolio (products)
 *   - Converting Entity objects to DTOs before returning to controller
 */
@Service
@RequiredArgsConstructor
public class InvestorService {

    private final InvestorRepository investorRepository;

    /**
     * Retrieves a single investor and their full portfolio
     * by ID, mapped to a DTO.
     *
     * @param investorId the ID of the investor to retrieve
     * @return InvestorDTO containing decrypted investor details and products
     * @throws ResourceNotFoundException if no investor exists with this ID
     */
    public InvestorDTO getInvestorById(Long investorId) {

        Investor investor = investorRepository.findById(investorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Investor not found with id: " + investorId
                ));

        return mapToDTO(investor);
    }

    /**
     * Retrieves all investors in the system, mapped to DTOs.
     * Used for an admin-style overview if needed.
     */
    public List<InvestorDTO> getAllInvestors() {
        return investorRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    /**
     * Converts an Investor entity (with encrypted fields)
     * into an InvestorDTO (with decrypted, frontend-ready fields).
     *
     * Decryption happens automatically when JPA reads the entity
     * via the AttributeConverter - by the time we reach this method,
     * the fields are already plain text in memory.
     */
    private InvestorDTO mapToDTO(Investor investor) {

        List<InvestmentProductDTO> productDTOs = investor.getProducts() == null
                ? List.of()
                : investor.getProducts().stream()
                .map(this::mapProductToDTO)
                .toList();

        return InvestorDTO.builder()
                .id(investor.getId())
                .idNumber(investor.getIdNumber())
                .firstName(investor.getFirstName())
                .lastName(investor.getLastName())
                .email(investor.getEmail())
                .age(investor.getAge())
                .products(productDTOs)
                .build();
    }

    /**
     * Converts an InvestmentProduct entity into its DTO,
     * including the calculated maximum withdrawal amount
     * (90% of current balance) used by the frontend to
     * guide the investor before they submit a withdrawal.
     */
    private InvestmentProductDTO mapProductToDTO(InvestmentProduct product) {

        BigDecimal maxWithdrawal = product.getCurrentBalance()
                .multiply(BigDecimal.valueOf(0.90))
                .setScale(2, RoundingMode.DOWN);

        return InvestmentProductDTO.builder()
                .id(product.getId())
                .productName(product.getProductName())
                .productType(product.getProductType())
                .currentBalance(product.getCurrentBalance())
                .maximumWithdrawalAmount(maxWithdrawal)
                .build();
    }
}