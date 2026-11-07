package com.nexo_chain.modules.seed.dto;

import java.time.LocalDateTime;

public record SeedCleanupResultDTO(
        String operation,
        boolean cleared,
        boolean adminRetained,
        String superAdminEmail,
        LocalDateTime generatedAt
) {
}
