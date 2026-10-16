package com.nexo_chain.modules.products.dto;

import com.nexo_chain.modules.products.enums.UnitOfMeasure;
import jakarta.validation.constraints.*;

import java.util.UUID;

public record UpdateProductDTO(

        UUID companyId,

        @Size(max = 80, message = "SKU cannot exceed 80 characters")
        String sku,

        @Size(min = 2, max = 150, message = "Name must be between 2 and 150 characters")
        String name,

        String description,

        @Size(max = 100, message = "Category cannot exceed 100 characters")
        String category,

        UnitOfMeasure unitOfMeasure,

        Boolean active

) {
}
