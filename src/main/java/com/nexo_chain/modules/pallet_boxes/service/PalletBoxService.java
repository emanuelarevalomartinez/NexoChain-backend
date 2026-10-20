package com.nexo_chain.modules.pallet_boxes.service;

import com.nexo_chain.modules.pallet_boxes.dto.AssignBoxToPalletDTO;
import com.nexo_chain.modules.pallet_boxes.dto.PalletBoxResponseDTO;

import java.util.List;
import java.util.UUID;

public interface PalletBoxService {
    PalletBoxResponseDTO assignBoxToPallet(AssignBoxToPalletDTO assignBoxToPalletDTO);
    void removeBoxFromPallet(UUID boxId);
    PalletBoxResponseDTO findPalletBoxByBoxId(UUID boxId);
    List<PalletBoxResponseDTO> findBoxesByPalletId(UUID palletId);
}
