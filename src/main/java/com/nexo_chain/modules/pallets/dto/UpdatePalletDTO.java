package com.nexo_chain.modules.pallets.dto;

import com.nexo_chain.modules.pallets.enums.PalletStatus;
import jakarta.validation.constraints.Size;

public record UpdatePalletDTO(

        @Size(max = 100, message = "Pallet code cannot exceed 100 characters")
        String palletCode,

        PalletStatus status,

        java.util.List<java.util.UUID> boxIds

) {
}
