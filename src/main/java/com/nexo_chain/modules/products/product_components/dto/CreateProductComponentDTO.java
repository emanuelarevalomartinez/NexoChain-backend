package com.nexo_chain.modules.products.product_components.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateProductComponentDTO(

        @NotNull(message = "Product ID is required")
        UUID productId,

        @NotNull(message = "Component product ID is required")
        UUID componentProductId,

        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.0001", message = "Quantity must be greater than 0")
        BigDecimal quantity

) {
}
