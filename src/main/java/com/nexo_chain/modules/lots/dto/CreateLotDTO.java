package com.nexo_chain.modules.lots.dto;

import com.nexo_chain.modules.lots.enums.LotQuality;
import com.nexo_chain.modules.lots.enums.LotStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateLotDTO(

        @NotNull(message = "Product ID is required")
        UUID productId,

        UUID previousCompanyId,

        @NotBlank(message = "Lot code is required")
        @Size(max = 100, message = "Lot code cannot exceed 100 characters")
        String lotCode,

        LotStatus status,

        LotQuality quality,

        @NotNull(message = "Initial quantity is required")
        @DecimalMin(value = "0.0001", message = "Initial quantity must be greater than 0")
        BigDecimal initialQuantity,

        LocalDate manufactureDate,

        LocalDate expirationDate

) {
}
