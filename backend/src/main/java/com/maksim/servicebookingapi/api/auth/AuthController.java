package com.maksim.servicebookingapi.api.auth;

import com.maksim.servicebookingapi.api.auth.dto.LoginRequest;
import com.maksim.servicebookingapi.api.auth.dto.TokenResponse;
import com.maksim.servicebookingapi.service.auth.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public TokenResponse login(@RequestBody @Valid LoginRequest req) {
        return authService.login(req);
    }
}
