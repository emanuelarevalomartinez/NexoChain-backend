package com.nexo_chain.modules.products.product_components.dto;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateProductComponentDTO(

        UUID componentProductId,

        @DecimalMin(value = "0.0001", message = "Quantity must be greater than 0")
        BigDecimal quantity

) {
}
