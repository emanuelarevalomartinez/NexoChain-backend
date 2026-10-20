package com.nexo_chain.modules.categories.dto;

import jakarta.validation.constraints.*;

import java.util.UUID;

public record UpdateCategoryDTO(

        UUID companyId,

        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        String description,

        Boolean active

) {
}
