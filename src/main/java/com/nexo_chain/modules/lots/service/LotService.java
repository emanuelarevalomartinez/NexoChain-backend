package com.nexo_chain.modules.lots.service;

import com.nexo_chain.modules.lots.dto.*;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.shared.response.PageResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface LotService {
    LotResponseDTO createLot(CreateLotDTO createLotDTO);
    LotResponseDTO updateLot(UUID id, UpdateLotDTO updateLotDTO);
    PageResponse<LotResponseDTO> findAllLots(int page, int size);
    PageResponse<LotResponseDTO> searchLots(LotSearchParams params);
    LotResponseDTO findLotById(UUID id);
    LotEntity findLotEntityById(UUID id);
    void deleteLot(UUID id);

    LotResponseDTO uploadLotImage(UUID id, MultipartFile file);
    LotResponseDTO deleteLotImage(UUID id);
    Resource loadLotImage(UUID id);
}
