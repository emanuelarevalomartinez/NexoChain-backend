package com.nexo_chain.modules.companies.dto;

import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.shared.files.ImageUrlResolver;
import com.nexo_chain.shared.files.ImageFolder;
import com.nexo_chain.modules.companies.enums.CompanyStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record CompanyResponseDTO(
        UUID id,
        String name,
        String taxIdentifier,
        String email,
        String phone,
        String address,
        String imageUrl,
        CompanyStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static CompanyResponseDTO fromEntity(CompanyEntity company) {

        return new CompanyResponseDTO(
                company.getId(),
                company.getName(),
                company.getTaxIdentifier(),
                company.getEmail(),
                company.getPhone(),
                company.getAddress(),
                ImageUrlResolver.resolve(ImageFolder.COMPANIES, company.getId(), company.getImageFileName()),
                company.getStatus(),
                company.getCreatedAt(),
                company.getUpdatedAt()
        );
    }
}
