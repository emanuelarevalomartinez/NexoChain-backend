package com.nexo_chain.modules.pallet_boxes.dto;

import com.nexo_chain.modules.pallet_boxes.entity.PalletBoxEntity;

import java.time.LocalDateTime;
import java.util.UUID;

public record PalletBoxResponseDTO(
        UUID boxId,
        String boxCode,
        UUID palletId,
        String palletCode,
        LocalDateTime addedAt
) {

    public static PalletBoxResponseDTO fromEntity(PalletBoxEntity entity) {

        return new PalletBoxResponseDTO(
                entity.getBox() != null ? entity.getBox().getId() : null,
                entity.getBox() != null ? entity.getBox().getBoxCode() : null,
                entity.getPallet() != null ? entity.getPallet().getId() : null,
                entity.getPallet() != null ? entity.getPallet().getPalletCode() : null,
                entity.getAddedAt()
        );
    }
}
