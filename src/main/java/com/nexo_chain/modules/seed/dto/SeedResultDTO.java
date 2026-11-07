package com.nexo_chain.modules.seed.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record SeedResultDTO(
        String operation,
        boolean cleared,
        String superAdminEmail,
        Map<String, Integer> created,
        LocalDateTime generatedAt
) {
}
