package com.enviro.assessment.junior.thabiso.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Data Transfer Object for Investor.
 *
 * This is what gets sent to the frontend — notice it contains
 * decrypted, readable data. The encryption/decryption happens
 * transparently in the model layer via AttributeConverter.
 *
 * We never expose the raw Entity directly to the API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvestorDTO {

    private Long id;

    // SA ID number - decrypted before being sent to frontend
    private String idNumber;

    private String firstName;

    private String lastName;

    private String email;

    private int age;

    // Investor's list of investment products
    private List<InvestmentProductDTO> products;
}