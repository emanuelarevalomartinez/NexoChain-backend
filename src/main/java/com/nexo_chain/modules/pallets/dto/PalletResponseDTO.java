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
        long boxCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static PalletResponseDTO fromEntity(PalletEntity pallet) {
        return fromEntity(pallet, 0);
    }

    public static PalletResponseDTO fromEntity(PalletEntity pallet, long boxCount) {

        return new PalletResponseDTO(
                pallet.getId(),
                pallet.getCompany() != null ? pallet.getCompany().getId() : null,
                pallet.getPalletCode(),
                pallet.getStatus(),
                pallet.getQrToken(),
                boxCount,
                pallet.getCreatedAt(),
                pallet.getUpdatedAt()
        );
    }
}
