package com.nexo_chain.modules.box_lots.dto;

import com.nexo_chain.modules.box_lots.entity.BoxLotEntity;

import java.math.BigDecimal;
import java.util.UUID;

public record BoxLotResponseDTO(
        UUID boxId,
        String boxCode,
        UUID lotId,
        String lotCode,
        BigDecimal quantity
) {

    public static BoxLotResponseDTO fromEntity(BoxLotEntity entity) {

        return new BoxLotResponseDTO(
                entity.getBox() != null ? entity.getBox().getId() : null,
                entity.getBox() != null ? entity.getBox().getBoxCode() : null,
                entity.getLot() != null ? entity.getLot().getId() : null,
                entity.getLot() != null ? entity.getLot().getLotCode() : null,
                entity.getQuantity()
        );
    }
}
