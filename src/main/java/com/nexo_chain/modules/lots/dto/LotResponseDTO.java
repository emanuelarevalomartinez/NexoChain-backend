package com.nexo_chain.modules.lots.dto;

import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.enums.LotQuality;
import com.nexo_chain.modules.lots.enums.LotStatus;
import com.nexo_chain.modules.products.enums.UnitOfMeasure;
import com.nexo_chain.shared.files.ImageFolder;
import com.nexo_chain.shared.files.ImageUrlResolver;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record LotResponseDTO(
        UUID id,
        UUID productId,
        String productName,
        String productSku,
        UnitOfMeasure unitOfMeasure,
        UUID originCompanyId,
        String originCompanyName,
        UUID previousCompanyId,
        String previousCompanyName,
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
                lot.getProduct() != null ? lot.getProduct().getSku() : null,
                lot.getProduct() != null ? lot.getProduct().getUnitOfMeasure() : null,
                lot.getOriginCompany() != null ? lot.getOriginCompany().getId() : null,
                lot.getOriginCompany() != null ? lot.getOriginCompany().getName() : null,
                lot.getPreviousCompany() != null ? lot.getPreviousCompany().getId() : null,
                lot.getPreviousCompany() != null ? lot.getPreviousCompany().getName() : null,
                lot.getLotCode(),
                lot.getQrToken(),
                lot.getStatus(),
                lot.getQuality(),
                ImageUrlResolver.resolve(ImageFolder.LOTS, lot.getId(), lot.getImageFileName()),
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
