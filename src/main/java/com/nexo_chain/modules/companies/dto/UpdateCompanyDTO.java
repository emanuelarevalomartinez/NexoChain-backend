package com.nexo_chain.modules.companies.dto;

import com.nexo_chain.modules.companies.enums.CompanyStatus;
import jakarta.validation.constraints.*;

public record UpdateCompanyDTO(

        @Size(min = 2, max = 150, message = "Name must be between 2 and 150 characters")
        String name,

        @Size(max = 50, message = "Tax identifier cannot exceed 50 characters")
        String taxIdentifier,

        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email cannot exceed 150 characters")
        String email,

        @Size(max = 30, message = "Phone cannot exceed 30 characters")
        String phone,

        String address,

        CompanyStatus status

) {
}
