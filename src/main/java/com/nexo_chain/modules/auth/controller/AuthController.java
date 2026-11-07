package com.nexo_chain.modules.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;


import com.nexo_chain.modules.auth.dto.*;
import com.nexo_chain.modules.companies.dto.CompanyResponseDTO;
import com.nexo_chain.modules.companies.service.CompanyService;
import com.nexo_chain.modules.users.dto.UserResponseDTO;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import com.nexo_chain.modules.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Authentication", description = "User and company registration, login, authenticated profile, and token refresh.")
@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CompanyService companyService;

    @PostMapping("/register")
    @Operation(summary = "Register user", description = "Register user. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created successfully")
    public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody RegisterUserDTO registerUserDTO) {

        authService.register(registerUserDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Successfully created user",
                null
        );
    }

    @PostMapping("/register-company")
    @Operation(summary = "Register company", description = "Register company. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created successfully")
    public ResponseEntity<ApiResponse<CompanyResponseDTO>> registerCompany(
            @Valid @RequestBody RegisterCompanyDTO registerCompanyDTO
    ) {

        CompanyResponseDTO company = companyService.registerCompany(registerCompanyDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Company registered successfully.",
                company
        );
    }

    @PostMapping("/login")
    @Operation(summary = "Log in", description = "Log in. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<LoginResponseDTO>> login(@Valid @RequestBody LoginUserDTO loginUserDTO) {

        LoginResponseDTO user = authService.login(loginUserDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                user
        );
    }

    @GetMapping("/me")
    @Operation(summary = "Get authenticated user", description = "Get authenticated user. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<UserResponseDTO>> me(
            Authentication authentication
    ) {
        UserResponseDTO user = authService.me(authentication);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                user
        );
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", description = "Refresh access token. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ApiResponse<RefreshTokenResponseDTO> refresh(
            @Valid @RequestBody RefreshTokenDTO refreshTokenRequestDTO
    ) {
        RefreshTokenResponseDTO response = authService.refresh(refreshTokenRequestDTO.refreshToken());

        return new ApiResponse<>(
                200,
                "AUTH_REFRESH_SUCCESS",
                null,
                "AUTH",
                response,
                null
        );
    }


}
