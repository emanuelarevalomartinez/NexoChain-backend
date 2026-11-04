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
        long lotCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static BoxResponseDTO fromEntity(BoxEntity box) {
        return fromEntity(box, 0);
    }

    public static BoxResponseDTO fromEntity(BoxEntity box, long lotCount) {

        return new BoxResponseDTO(
                box.getId(),
                box.getCompany() != null ? box.getCompany().getId() : null,
                box.getBoxCode(),
                box.getStatus(),
                box.getQrToken(),
                lotCount,
                box.getCreatedAt(),
                box.getUpdatedAt()
        );
    }
}
