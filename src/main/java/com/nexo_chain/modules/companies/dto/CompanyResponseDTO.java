package com.nexo_chain.modules.companies.dto;

import com.nexo_chain.modules.companies.entity.CompanyEntity;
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
                company.getStatus(),
                company.getCreatedAt(),
                company.getUpdatedAt()
        );
    }
}
