package com.nexo_chain.modules.users.dto;

public record UserSearchParams(
        int page,
        int size,
        boolean ascending,
        String searchTerm
) {
}
