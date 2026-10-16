package com.nexo_chain.modules.products.dto;

import com.nexo_chain.modules.products.enums.UnitOfMeasure;
import jakarta.validation.constraints.*;

import java.util.UUID;

public record CreateProductDTO(

        @NotNull(message = "Company ID is required")
        UUID companyId,

        @NotBlank(message = "SKU is required")
        @Size(max = 80, message = "SKU cannot exceed 80 characters")
        String sku,

        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 150, message = "Name must be between 2 and 150 characters")
        String name,

        String description,

        @Size(max = 100, message = "Category cannot exceed 100 characters")
        String category,

        @NotNull(message = "Unit of measure is required")
        UnitOfMeasure unitOfMeasure,

        @NotNull(message = "Active status is required")
        Boolean active

) {
}
