package com.nexo_chain.modules.inventory.dto;

import com.nexo_chain.modules.inventory.entity.InventoryBalanceEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record InventoryBalanceResponseDTO(
        UUID id,
        UUID companyId,
        UUID lotId,
        String lotCode,
        UUID productId,
        String productName,
        BigDecimal quantityAvailable,
        LocalDateTime updatedAt
) {

    public static InventoryBalanceResponseDTO fromEntity(InventoryBalanceEntity balance) {

        return new InventoryBalanceResponseDTO(
                balance.getId(),
                balance.getCompany() != null ? balance.getCompany().getId() : null,
                balance.getLot() != null ? balance.getLot().getId() : null,
                balance.getLot() != null ? balance.getLot().getLotCode() : null,
                balance.getLot() != null && balance.getLot().getProduct() != null
                        ? balance.getLot().getProduct().getId() : null,
                balance.getLot() != null && balance.getLot().getProduct() != null
                        ? balance.getLot().getProduct().getName() : null,
                balance.getQuantityAvailable(),
                balance.getUpdatedAt()
        );
    }
}
