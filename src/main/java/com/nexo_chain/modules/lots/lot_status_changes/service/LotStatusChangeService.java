package com.nexo_chain.modules.lots.lot_status_changes.service;

import com.nexo_chain.modules.lots.lot_status_changes.dto.CreateLotStatusChangeDTO;
import com.nexo_chain.modules.lots.lot_status_changes.dto.LotStatusChangeResponseDTO;
import com.nexo_chain.shared.response.PageResponse;

import java.util.UUID;

public interface LotStatusChangeService {
    PageResponse<LotStatusChangeResponseDTO> findStatusChanges(UUID lotId, int page, int size);
    LotStatusChangeResponseDTO changeStatus(UUID lotId, CreateLotStatusChangeDTO createLotStatusChangeDTO);
}
