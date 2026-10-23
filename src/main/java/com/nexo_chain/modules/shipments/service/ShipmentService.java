package com.nexo_chain.modules.shipments.service;

import com.nexo_chain.modules.shipments.dto.CreateShipmentDTO;
import com.nexo_chain.modules.shipments.dto.CreateShipmentItemDTO;
import com.nexo_chain.modules.shipments.dto.ShipmentResponseDTO;
import com.nexo_chain.modules.shipments.dto.ShipmentSearchParams;
import com.nexo_chain.modules.shipments.dto.UpdateShipmentDTO;
import com.nexo_chain.modules.shipments.dto.UpdateShipmentItemDTO;
import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import com.nexo_chain.shared.response.PageResponse;

import java.util.UUID;

public interface ShipmentService {

    ShipmentResponseDTO createShipment(CreateShipmentDTO createShipmentDTO);

    ShipmentResponseDTO updateShipment(UUID id, UpdateShipmentDTO updateShipmentDTO);

    ShipmentResponseDTO findShipmentById(UUID id);

    PageResponse<ShipmentResponseDTO> findAllShipments(int page, int size);

    PageResponse<ShipmentResponseDTO> searchShipments(ShipmentSearchParams params);

    ShipmentResponseDTO addItem(UUID shipmentId, CreateShipmentItemDTO createShipmentItemDTO);

    ShipmentResponseDTO updateItem(UUID shipmentId, UUID itemId, UpdateShipmentItemDTO updateShipmentItemDTO);

    ShipmentResponseDTO removeItem(UUID shipmentId, UUID itemId);

    ShipmentResponseDTO dispatchShipment(UUID id);

    ShipmentResponseDTO cancelShipment(UUID id);

    void deleteShipment(UUID id);

    ShipmentEntity findShipmentEntityById(UUID id);
}
