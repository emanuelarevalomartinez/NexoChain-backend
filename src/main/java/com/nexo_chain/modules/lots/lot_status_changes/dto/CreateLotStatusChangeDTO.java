package com.nexo_chain.modules.lots.lot_status_changes.dto;

import com.nexo_chain.modules.lots.enums.LotStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateLotStatusChangeDTO(

        @NotNull(message = "New status is required")
        LotStatus toStatus,

        @NotBlank(message = "Reason is required")
        String reason

) {
}
