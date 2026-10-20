package com.nexo_chain.modules.auth.dto;

import com.nexo_chain.modules.companies.enums.CompanyStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterCompanyDTO(

        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 150, message = "Name must be between 2 and 150 characters")
        String name,

        @NotBlank(message = "Tax identifier is required")
        @Size(max = 50, message = "Tax identifier cannot exceed 50 characters")
        String taxIdentifier,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email cannot exceed 150 characters")
        String email,

        @NotBlank(message = "Phone is required")
        @Size(max = 30, message = "Phone cannot exceed 30 characters")
        String phone,

        @NotBlank(message = "Address is required")
        String address

) {
}
