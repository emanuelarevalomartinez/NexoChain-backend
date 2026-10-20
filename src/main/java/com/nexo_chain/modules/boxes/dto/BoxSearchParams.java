package com.nexo_chain.modules.boxes.dto;

import com.nexo_chain.modules.boxes.enums.BoxStatus;

public record BoxSearchParams(
        int page,
        int size,
        boolean ascending,
        String searchTerm,
        BoxStatus status
) {
}
