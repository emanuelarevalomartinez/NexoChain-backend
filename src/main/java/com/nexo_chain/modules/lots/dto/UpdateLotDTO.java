package com.nexo_chain.modules.lots.dto;

import com.nexo_chain.modules.lots.enums.LotQuality;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateLotDTO(

        @Size(max = 100, message = "Lot code cannot exceed 100 characters")
        String lotCode,

        UUID previousCompanyId,

        LotQuality quality,

        LocalDate manufactureDate,

        LocalDate expirationDate

) {
}
