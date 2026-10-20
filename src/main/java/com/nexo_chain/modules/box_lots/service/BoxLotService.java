package com.nexo_chain.modules.box_lots.service;

import com.nexo_chain.modules.box_lots.dto.BoxLotResponseDTO;
import com.nexo_chain.modules.box_lots.dto.CreateBoxLotDTO;
import com.nexo_chain.modules.box_lots.dto.UpdateBoxLotDTO;

import java.util.List;
import java.util.UUID;

public interface BoxLotService {
    BoxLotResponseDTO createBoxLot(CreateBoxLotDTO createBoxLotDTO);
    BoxLotResponseDTO updateBoxLot(UUID boxId, UUID lotId, UpdateBoxLotDTO updateBoxLotDTO);
    void deleteBoxLot(UUID boxId, UUID lotId);
    List<BoxLotResponseDTO> findLotsByBoxId(UUID boxId);
    List<BoxLotResponseDTO> findBoxesByLotId(UUID lotId);
}
