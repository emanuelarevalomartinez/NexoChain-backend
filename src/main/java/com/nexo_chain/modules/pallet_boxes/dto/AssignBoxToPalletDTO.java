package com.nexo_chain.modules.pallet_boxes.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssignBoxToPalletDTO(

        @NotNull(message = "Box ID is required")
        UUID boxId,

        @NotNull(message = "Pallet ID is required")
        UUID palletId

) {
}
