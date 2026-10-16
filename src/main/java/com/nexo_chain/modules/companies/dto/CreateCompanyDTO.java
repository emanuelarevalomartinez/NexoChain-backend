package com.nexo_chain.modules.companies.dto;

import com.nexo_chain.modules.companies.enums.CompanyStatus;
import jakarta.validation.constraints.*;

public record CreateCompanyDTO(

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
        String address,

        @NotNull(message = "Status is required")
        CompanyStatus status

) {
}