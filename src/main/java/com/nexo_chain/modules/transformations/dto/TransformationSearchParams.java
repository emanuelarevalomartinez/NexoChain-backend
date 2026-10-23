package com.nexo_chain.modules.transformations.dto;

import com.nexo_chain.modules.transformations.enums.TransformationStatus;
import com.nexo_chain.modules.transformations.enums.TransformationType;

public record TransformationSearchParams(
        int page,
        int size,
        boolean ascending,
        String searchTerm,
        TransformationType type,
        TransformationStatus status
) {
}
