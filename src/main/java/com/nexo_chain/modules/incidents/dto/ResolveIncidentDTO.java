package com.nexo_chain.modules.incidents.dto;

import jakarta.validation.constraints.NotBlank;

public record ResolveIncidentDTO(

        @NotBlank(message = "Resolution is required")
        String resolution

) {
}
