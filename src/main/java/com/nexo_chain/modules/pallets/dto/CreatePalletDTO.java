package com.nexo_chain.modules.pallets.dto;

import com.nexo_chain.modules.pallets.enums.PalletStatus;
import jakarta.validation.constraints.*;

import java.util.List;
import java.util.UUID;

public record CreatePalletDTO(

        @NotNull(message = "Company ID is required")
        UUID companyId,

        @NotBlank(message = "Pallet code is required")
        @Size(max = 100, message = "Pallet code cannot exceed 100 characters")
        String palletCode,

        PalletStatus status,

        List<UUID> boxIds

) {
}
