package com.nexo_chain.modules.seed.controller;

import com.nexo_chain.modules.seed.dto.SeedCleanupResultDTO;
import com.nexo_chain.modules.seed.dto.SeedResultDTO;
import com.nexo_chain.modules.seed.service.SeedService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/seed")
@Tag(
        name = "Seed",
        description = "Administrative operations for database cleanup, cleanup preserving the configured superadmin, "
                + "demo data generation, and superadmin recovery. Cleanup and demo data require SUPER_ADMIN."
)
public class SeedController {

    private final SeedService seedService;

    public SeedController(SeedService seedService) {
        this.seedService = seedService;
    }

    @Operation(
            summary = "Clear absolutely all system data",
            description = "Deletes every row in the current schema with TRUNCATE ... CASCADE. The table structure is "
                    + "preserved, but users and the superadmin are also deleted."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Database cleared successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing, invalid, or expired token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "The user is not SUPER_ADMIN"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error while clearing the database")
    })
    @SecurityRequirement(name = "JavaBearerAuth")
    @PostMapping("/clear")
    public ResponseEntity<ApiResponse<SeedResultDTO>> clearAll() {
        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Database cleared successfully",
                seedService.clearAll()
        );
    }

    @Operation(
            summary = "Clear all data except the configured superadmin",
            description = "Deletes every row in the current schema except the user configured in "
                    + "app.bootstrap.super-admin.email. All companies, users, catalog data, inventory, shipments, "
                    + "receipts, transformations, incidents, reminders, and audit records are removed. The superadmin "
                    + "is detached from any company and kept with its current password, role, and active status. "
                    + "If the configured superadmin does not exist, the operation is rejected with 404 and no data is "
                    + "deleted."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "All data except the configured superadmin was deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing, invalid, or expired token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "The user is not SUPER_ADMIN"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "The configured superadmin does not exist"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error while clearing the database")
    })
    @SecurityRequirement(name = "JavaBearerAuth")
    @PostMapping("/clear-keep-admin")
    public ResponseEntity<ApiResponse<SeedCleanupResultDTO>> clearAllExceptAdmin() {
        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Database cleared successfully, keeping the configured superadmin",
                seedService.clearAllExceptAdmin()
        );
    }

    @Operation(
            summary = "Create the complete demo data set",
            description = "Optionally clears the database and creates companies, users, categories, products, lots, "
                    + "inventory, boxes, pallets, shipments, receipts, incidents, transformations, reminders, and audit "
                    + "records with dates relative to the execution time. The configured superadmin is restored at the end."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Demo data created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid reset parameter"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing, invalid, or expired token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "The user is not SUPER_ADMIN"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Data already exists and reset is false"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error while creating demo data")
    })
    @SecurityRequirement(name = "JavaBearerAuth")
    @PostMapping("/demo")
    public ResponseEntity<ApiResponse<SeedResultDTO>> seedDemo(
            @RequestParam(defaultValue = "true") boolean reset
    ) {
        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Demo data generated successfully",
                seedService.seedDemo(reset)
        );
    }

    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Superadmin created or restored"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid or expired token when users already exist"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Users already exist and the requester is not SUPER_ADMIN"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error while creating or restoring the superadmin")
    })
    @Operation(
            summary = "Create or restore the superadmin",
            description = "Creates the configured superadmin when it does not exist. When it exists, resets its password, "
                    + "role, active status, and removes any company association, matching the startup bootstrap behavior. "
                    + "When the database has no users, recovery is allowed without a token; when users already exist, a "
                    + "SUPER_ADMIN token is required."
    )
    @PostMapping("/admin")
    public ResponseEntity<ApiResponse<SeedResultDTO>> seedAdmin(Authentication authentication) {
        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Super administrator created or restored successfully",
                seedService.seedAdmin(authentication)
        );
    }
}
