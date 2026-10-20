package com.nexo_chain.modules.boxes.dto;

import com.nexo_chain.modules.boxes.enums.BoxStatus;
import jakarta.validation.constraints.Size;

public record UpdateBoxDTO(

        @Size(max = 100, message = "Box code cannot exceed 100 characters")
        String boxCode,

        BoxStatus status

) {
}
