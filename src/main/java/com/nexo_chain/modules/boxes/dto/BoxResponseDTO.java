package com.nexo_chain.modules.boxes.dto;

import com.nexo_chain.modules.boxes.entity.BoxEntity;
import com.nexo_chain.modules.boxes.enums.BoxStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record BoxResponseDTO(
        UUID id,
        UUID companyId,
        String boxCode,
        BoxStatus status,
        UUID qrToken,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static BoxResponseDTO fromEntity(BoxEntity box) {

        return new BoxResponseDTO(
                box.getId(),
                box.getCompany() != null ? box.getCompany().getId() : null,
                box.getBoxCode(),
                box.getStatus(),
                box.getQrToken(),
                box.getCreatedAt(),
                box.getUpdatedAt()
        );
    }
}
