package com.enviro.assessment.junior.thabiso.service;

import com.enviro.assessment.junior.thabiso.dto.AuthResponse;
import com.enviro.assessment.junior.thabiso.dto.LoginRequest;
import com.enviro.assessment.junior.thabiso.model.AppUser;
import com.enviro.assessment.junior.thabiso.repository.AppUserRepository;
import com.enviro.assessment.junior.thabiso.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        AppUser user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String token = jwtUtil.generateToken(user.getEmail());
        String fullName = user.getInvestor().getFirstName() + " " + user.getInvestor().getLastName();

        return new AuthResponse(token, user.getInvestor().getId(), fullName);
    }
}