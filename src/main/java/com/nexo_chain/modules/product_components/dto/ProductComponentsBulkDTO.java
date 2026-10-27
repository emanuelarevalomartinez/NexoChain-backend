package com.nexo_chain.modules.product_components.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record ProductComponentsBulkDTO(

        @NotNull(message = "Product ID is required")
        UUID productId,

        @NotNull(message = "Components are required")
        @Size(max = 200, message = "A product cannot have more than 200 components")
        List<@NotNull(message = "Component entry is required") @Valid ProductComponentItemDTO> components

) {
}
