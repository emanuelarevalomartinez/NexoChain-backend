package com.nexo_chain.modules.inventory.controller;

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

@RestController
@RequestMapping("/inventory")
@AllArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/balances")
    public ResponseEntity<ApiResponse<PageResponse<InventoryBalanceResponseDTO>>> findAllBalances(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<InventoryBalanceResponseDTO> balances =
                inventoryService.findAllBalances(page, size);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, balances);
    }

    @GetMapping("/balances/search")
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
    public ResponseEntity<ApiResponse<PageResponse<InventoryMovementResponseDTO>>> findAllMovements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<InventoryMovementResponseDTO> movements =
                inventoryService.findAllMovements(page, size);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, movements);
    }

    @GetMapping("/movements/search")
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
