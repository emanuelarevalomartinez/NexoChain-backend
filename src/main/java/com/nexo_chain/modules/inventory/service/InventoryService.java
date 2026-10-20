package com.nexo_chain.modules.inventory.service;

import com.nexo_chain.modules.inventory.dto.CreateInventoryAdjustmentDTO;
import com.nexo_chain.modules.inventory.dto.InventoryBalanceResponseDTO;
import com.nexo_chain.modules.inventory.dto.InventoryMovementResponseDTO;
import com.nexo_chain.modules.inventory.dto.InventorySearchParams;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.shared.response.PageResponse;

import java.util.UUID;

public interface InventoryService {
    void registerLotCreated(LotEntity lot, UUID createdBy);
    void registerAdjustment(CreateInventoryAdjustmentDTO createInventoryAdjustmentDTO);
    boolean hasMovements(UUID lotId);
    PageResponse<InventoryBalanceResponseDTO> findAllBalances(int page, int size);
    PageResponse<InventoryBalanceResponseDTO> searchBalances(InventorySearchParams params);
    PageResponse<InventoryMovementResponseDTO> findAllMovements(int page, int size);
    PageResponse<InventoryMovementResponseDTO> searchMovements(InventorySearchParams params);
}
