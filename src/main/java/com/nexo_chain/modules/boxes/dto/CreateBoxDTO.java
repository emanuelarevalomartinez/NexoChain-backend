package com.nexo_chain.modules.boxes.dto;

import com.nexo_chain.modules.boxes.enums.BoxStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;
import java.util.UUID;

public record CreateBoxDTO(

        @NotNull(message = "Company ID is required")
        UUID companyId,

        @NotBlank(message = "Box code is required")
        @Size(max = 100, message = "Box code cannot exceed 100 characters")
        String boxCode,

        BoxStatus status,

        List<@Valid BoxLotItemDTO> lots

) {
}
