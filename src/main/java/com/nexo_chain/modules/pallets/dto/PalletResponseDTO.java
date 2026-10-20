package com.nexo_chain.modules.pallets.dto;

import com.nexo_chain.modules.pallets.entity.PalletEntity;
import com.nexo_chain.modules.pallets.enums.PalletStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record PalletResponseDTO(
        UUID id,
        UUID companyId,
        String palletCode,
        PalletStatus status,
        UUID qrToken,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static PalletResponseDTO fromEntity(PalletEntity pallet) {

        return new PalletResponseDTO(
                pallet.getId(),
                pallet.getCompany() != null ? pallet.getCompany().getId() : null,
                pallet.getPalletCode(),
                pallet.getStatus(),
                pallet.getQrToken(),
                pallet.getCreatedAt(),
                pallet.getUpdatedAt()
        );
    }
}
