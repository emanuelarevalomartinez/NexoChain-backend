package com.nexo_chain.modules.inventory.service;

import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.inventory.dto.CreateInventoryAdjustmentDTO;
import com.nexo_chain.modules.inventory.dto.InventoryBalanceResponseDTO;
import com.nexo_chain.modules.inventory.dto.InventoryMovementResponseDTO;
import com.nexo_chain.modules.inventory.dto.InventorySearchParams;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.shared.response.PageResponse;

import java.math.BigDecimal;
import java.util.UUID;

public interface InventoryService {
    void registerLotCreated(LotEntity lot, UUID createdBy);
    void registerAdjustment(CreateInventoryAdjustmentDTO createInventoryAdjustmentDTO);
    void registerDispatchOut(CompanyEntity company, LotEntity lot, BigDecimal quantity,
                             UUID shipmentId, String notes, UUID createdBy);
    void registerReceiptIn(CompanyEntity company, LotEntity lot, BigDecimal quantity,
                           UUID receiptId, String notes, UUID createdBy);
    void registerTransformationConsumption(CompanyEntity company, LotEntity lot, BigDecimal quantity,
                                           UUID transformationId, String notes, UUID createdBy);
    void registerTransformationOutput(CompanyEntity company, LotEntity lot, BigDecimal quantity,
                                      UUID transformationId, String notes, UUID createdBy);
    BigDecimal getAvailableQuantity(UUID companyId, UUID lotId);
    boolean hasMovements(UUID lotId);
    boolean hasMovementsForShipment(UUID shipmentId);
    boolean hasMovementsForReceipt(UUID receiptId);
    boolean hasMovementsForTransformation(UUID transformationId);
    PageResponse<InventoryBalanceResponseDTO> findAllBalances(int page, int size);
    PageResponse<InventoryBalanceResponseDTO> searchBalances(InventorySearchParams params);
    PageResponse<InventoryMovementResponseDTO> findAllMovements(int page, int size);
    PageResponse<InventoryMovementResponseDTO> searchMovements(InventorySearchParams params);
}
