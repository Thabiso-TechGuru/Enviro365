package com.enviro.assessment.junior.thabiso.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private Long investorId;
    private String investorName;
}