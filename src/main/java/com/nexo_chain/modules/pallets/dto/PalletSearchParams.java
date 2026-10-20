package com.nexo_chain.modules.pallets.dto;

import com.nexo_chain.modules.pallets.enums.PalletStatus;

public record PalletSearchParams(
        int page,
        int size,
        boolean ascending,
        String searchTerm,
        PalletStatus status
) {
}
