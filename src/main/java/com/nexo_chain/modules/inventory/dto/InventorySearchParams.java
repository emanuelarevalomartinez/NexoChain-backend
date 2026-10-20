package com.nexo_chain.modules.inventory.dto;

public record InventorySearchParams(
        int page,
        int size,
        boolean ascending,
        String searchTerm
) {
}
