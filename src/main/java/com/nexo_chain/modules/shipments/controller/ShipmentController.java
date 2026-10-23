package com.nexo_chain.modules.shipments.controller;

import com.nexo_chain.modules.shipments.dto.*;
import com.nexo_chain.modules.shipments.enums.ShipmentStatus;
import com.nexo_chain.modules.shipments.service.ShipmentService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/shipments")
@AllArgsConstructor
public class ShipmentController {

    private final ShipmentService shipmentService;

    @PostMapping
    public ResponseEntity<ApiResponse<ShipmentResponseDTO>> createShipment(
            @Valid @RequestBody CreateShipmentDTO createShipmentDTO
    ) {

        ShipmentResponseDTO shipment = shipmentService.createShipment(createShipmentDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Shipment created successfully",
                shipment
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ShipmentResponseDTO>>> findAllShipments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<ShipmentResponseDTO> shipments = shipmentService.findAllShipments(page, size);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, shipments);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<ShipmentResponseDTO>>> searchShipments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "false") boolean ascending,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) ShipmentStatus status,
            @RequestParam(required = false) UUID originCompanyId,
            @RequestParam(required = false) UUID destinationCompanyId
    ) {

        ShipmentSearchParams params = new ShipmentSearchParams(
                page, size, ascending, searchTerm, status, originCompanyId, destinationCompanyId
        );

        PageResponse<ShipmentResponseDTO> shipments = shipmentService.searchShipments(params);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, shipments);
    }

    @GetMapping("/{id}/items")
    public ResponseEntity<ApiResponse<List<ShipmentItemResponseDTO>>> findShipmentItems(
            @PathVariable UUID id
    ) {

        List<ShipmentItemResponseDTO> items = shipmentService.findShipmentById(id).items();

        return ResponseHandler.generateResponse(HttpStatus.OK, null, items);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ShipmentResponseDTO>> findShipmentById(@PathVariable UUID id) {

        ShipmentResponseDTO shipment = shipmentService.findShipmentById(id);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, shipment);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ShipmentResponseDTO>> updateShipment(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateShipmentDTO updateShipmentDTO
    ) {

        ShipmentResponseDTO shipment = shipmentService.updateShipment(id, updateShipmentDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Shipment updated successfully",
                shipment
        );
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<ApiResponse<ShipmentResponseDTO>> addItem(
            @PathVariable UUID id,
            @Valid @RequestBody CreateShipmentItemDTO createShipmentItemDTO
    ) {

        ShipmentResponseDTO shipment = shipmentService.addItem(id, createShipmentItemDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Shipment item added successfully",
                shipment
        );
    }

    @PutMapping("/{id}/items/{itemId}")
    public ResponseEntity<ApiResponse<ShipmentResponseDTO>> updateItem(
            @PathVariable UUID id,
            @PathVariable UUID itemId,
            @Valid @RequestBody UpdateShipmentItemDTO updateShipmentItemDTO
    ) {

        ShipmentResponseDTO shipment = shipmentService.updateItem(id, itemId, updateShipmentItemDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Shipment item updated successfully",
                shipment
        );
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ResponseEntity<ApiResponse<ShipmentResponseDTO>> removeItem(
            @PathVariable UUID id,
            @PathVariable UUID itemId
    ) {

        ShipmentResponseDTO shipment = shipmentService.removeItem(id, itemId);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Shipment item removed successfully",
                shipment
        );
    }

    @PostMapping("/{id}/dispatch")
    public ResponseEntity<ApiResponse<ShipmentResponseDTO>> dispatchShipment(@PathVariable UUID id) {

        ShipmentResponseDTO shipment = shipmentService.dispatchShipment(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Shipment dispatched successfully",
                shipment
        );
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<ShipmentResponseDTO>> cancelShipment(@PathVariable UUID id) {

        ShipmentResponseDTO shipment = shipmentService.cancelShipment(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Shipment cancelled successfully",
                shipment
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Boolean>> deleteShipment(@PathVariable UUID id) {

        shipmentService.deleteShipment(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Shipment deleted successfully",
                null
        );
    }
}
