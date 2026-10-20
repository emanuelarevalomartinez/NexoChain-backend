package com.nexo_chain.modules.categories.dto;

public record CategorySearchParams(
        int page,
        int size,
        boolean ascending,
        String searchTerm
) {
}
