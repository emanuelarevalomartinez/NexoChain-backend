package com.nexo_chain.modules.search.dto;

import java.util.UUID;

public record GlobalSearchResultDTO(
        String type,
        UUID id,
        String title,
        String subtitle,
        String imageUrl
) {
}
