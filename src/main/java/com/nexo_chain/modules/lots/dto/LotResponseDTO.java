package com.nexo_chain.modules.lots.dto;

import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.enums.LotQuality;
import com.nexo_chain.modules.lots.enums.LotStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record LotResponseDTO(
        UUID id,
        UUID productId,
        String productName,
        UUID originCompanyId,
        UUID previousCompanyId,
        String lotCode,
        UUID qrToken,
        LotStatus status,
        LotQuality quality,
        String imageUrl,
        BigDecimal initialQuantity,
        LocalDate manufactureDate,
        LocalDate expirationDate,
        UUID createdById,
        String createdByName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static LotResponseDTO fromEntity(LotEntity lot) {

        return new LotResponseDTO(
                lot.getId(),
                lot.getProduct() != null ? lot.getProduct().getId() : null,
                lot.getProduct() != null ? lot.getProduct().getName() : null,
                lot.getOriginCompany() != null ? lot.getOriginCompany().getId() : null,
                lot.getPreviousCompany() != null ? lot.getPreviousCompany().getId() : null,
                lot.getLotCode(),
                lot.getQrToken(),
                lot.getStatus(),
                lot.getQuality(),
                lot.getImageFileName() != null && lot.getId() != null
                        ? "/lots/" + lot.getId() + "/image"
                        : null,
                lot.getInitialQuantity(),
                lot.getManufactureDate(),
                lot.getExpirationDate(),
                lot.getCreatedBy() != null ? lot.getCreatedBy().getId() : null,
                lot.getCreatedBy() != null ? lot.getCreatedBy().getFullName() : null,
                lot.getCreatedAt(),
                lot.getUpdatedAt()
        );
    }
}
