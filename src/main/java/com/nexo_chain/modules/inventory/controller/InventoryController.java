package com.nexo_chain.modules.inventory.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.nexo_chain.modules.inventory.dto.CreateInventoryAdjustmentDTO;
import com.nexo_chain.modules.inventory.dto.InventoryBalanceResponseDTO;
import com.nexo_chain.modules.inventory.dto.InventoryMovementResponseDTO;
import com.nexo_chain.modules.inventory.dto.InventorySearchParams;
import com.nexo_chain.modules.inventory.service.InventoryService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Inventory", description = "Query balances and movements, and register signed adjustments.")
@RestController
@RequestMapping("/inventory")
@AllArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/balances")
    @Operation(summary = "List inventory balances", description = "List inventory balances. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<InventoryBalanceResponseDTO>>> findAllBalances(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<InventoryBalanceResponseDTO> balances =
                inventoryService.findAllBalances(page, size);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, balances);
    }

    @GetMapping("/balances/search")
    @Operation(summary = "Search inventory balances", description = "Search inventory balances. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<InventoryBalanceResponseDTO>>> searchBalances(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "true") boolean ascending,
            @RequestParam(required = true) String searchTerm
    ) {

        InventorySearchParams params = new InventorySearchParams(page, size, ascending, searchTerm);
        PageResponse<InventoryBalanceResponseDTO> balances = inventoryService.searchBalances(params);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, balances);
    }

    @GetMapping("/movements")
    @Operation(summary = "List inventory movements", description = "List inventory movements. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<InventoryMovementResponseDTO>>> findAllMovements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<InventoryMovementResponseDTO> movements =
                inventoryService.findAllMovements(page, size);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, movements);
    }

    @GetMapping("/movements/search")
    @Operation(summary = "Search inventory movements", description = "Search inventory movements. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<PageResponse<InventoryMovementResponseDTO>>> searchMovements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "true") boolean ascending,
            @RequestParam(required = true) String searchTerm
    ) {

        InventorySearchParams params = new InventorySearchParams(page, size, ascending, searchTerm);
        PageResponse<InventoryMovementResponseDTO> movements = inventoryService.searchMovements(params);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, movements);
    }

    @PostMapping("/adjustments")
    @Operation(summary = "Register inventory adjustment", description = "Register inventory adjustment. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Resource created successfully")
    public ResponseEntity<ApiResponse<Boolean>> registerAdjustment(
            @Valid @RequestBody CreateInventoryAdjustmentDTO createInventoryAdjustmentDTO
    ) {

        inventoryService.registerAdjustment(createInventoryAdjustmentDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Inventory adjustment registered successfully",
                null
        );
    }
}
