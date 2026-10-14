package com.nexo_chain.modules.users.dto;

import com.nexo_chain.modules.users.enums.UserRole;
import jakarta.validation.constraints.*;

import java.util.UUID;

public record CreateUserDTO(

        @NotNull(message = "Company ID is required")
        UUID companyId,

        @NotBlank(message = "Full name is required")
        @Size(min = 3, max = 150, message = "Full name must be between 3 and 150 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email cannot exceed 150 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 255, message = "Password must be between 8 and 255 characters")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
                message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character"
        )
        String password,

        @NotNull(message = "Role is required")
        UserRole role,

        @NotNull(message = "Active status is required")
        Boolean isActive

) {
}
