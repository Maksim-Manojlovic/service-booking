package com.maksim.servicebookingapi.service.auth;

import com.maksim.servicebookingapi.api.auth.dto.LoginRequest;
import com.maksim.servicebookingapi.api.auth.dto.TokenResponse;
import com.maksim.servicebookingapi.common.exception.BadRequestException;
import com.maksim.servicebookingapi.persistence.repository.ProviderRepository;
import com.maksim.servicebookingapi.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final ProviderRepository providerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(ProviderRepository providerRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.providerRepository = providerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public TokenResponse login(LoginRequest req) {
        var provider = providerRepository.findByEmail(req.email())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        if (!passwordEncoder.matches(req.password(), provider.getPasswordHash())) {
            throw new BadRequestException("Invalid credentials");
        }

        String token = jwtService.generateToken(provider.getId(), provider.getEmail());
        return new TokenResponse(token);
    }
}
