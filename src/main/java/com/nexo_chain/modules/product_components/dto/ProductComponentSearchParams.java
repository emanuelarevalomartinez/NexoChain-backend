package com.nexo_chain.modules.product_components.dto;

import java.util.UUID;

public record ProductComponentSearchParams(
        int page,
        int size,
        boolean ascending,
        String searchTerm,
        UUID productId,
        Boolean active
) {
}
