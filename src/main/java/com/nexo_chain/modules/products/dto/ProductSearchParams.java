package com.nexo_chain.modules.products.dto;

import java.util.UUID;

public record ProductSearchParams(
        int page,
        int size,
        boolean ascending,
        String searchTerm,
        UUID categoryId
) {
}
