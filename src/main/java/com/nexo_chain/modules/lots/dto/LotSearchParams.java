package com.nexo_chain.modules.lots.dto;

import com.nexo_chain.modules.lots.enums.LotQuality;
import com.nexo_chain.modules.lots.enums.LotStatus;

import java.util.UUID;

public record LotSearchParams(
        int page,
        int size,
        boolean ascending,
        String searchTerm,
        LotStatus status,
        LotQuality quality,
        UUID productId
) {
}
