package com.nexo_chain.modules.lots.lot_status_changes.dto;

import com.nexo_chain.modules.lots.enums.LotStatus;
import com.nexo_chain.modules.lots.lot_status_changes.entity.LotStatusChangeEntity;

import java.time.LocalDateTime;
import java.util.UUID;

public record LotStatusChangeResponseDTO(
        UUID id,
        UUID lotId,
        LotStatus fromStatus,
        LotStatus toStatus,
        String reason,
        UUID changedById,
        String changedByName,
        LocalDateTime changedAt
) {

    public static LotStatusChangeResponseDTO fromEntity(LotStatusChangeEntity entity) {

        return new LotStatusChangeResponseDTO(
                entity.getId(),
                entity.getLot() != null ? entity.getLot().getId() : null,
                entity.getFromStatus(),
                entity.getToStatus(),
                entity.getReason(),
                entity.getChangedBy() != null ? entity.getChangedBy().getId() : null,
                entity.getChangedBy() != null ? entity.getChangedBy().getFullName() : null,
                entity.getChangedAt()
        );
    }
}
