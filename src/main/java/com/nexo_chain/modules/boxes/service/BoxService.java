package com.nexo_chain.modules.boxes.service;

import com.nexo_chain.modules.boxes.dto.*;
import com.nexo_chain.modules.boxes.entity.BoxEntity;
import com.nexo_chain.shared.response.PageResponse;

import java.util.UUID;

public interface BoxService {
    BoxResponseDTO createBox(CreateBoxDTO createBoxDTO);
    BoxResponseDTO updateBox(UUID id, UpdateBoxDTO updateBoxDTO);
    PageResponse<BoxResponseDTO> findAllBoxes(int page, int size);
    PageResponse<BoxResponseDTO> searchBoxes(BoxSearchParams params);
    BoxResponseDTO findBoxById(UUID id);
    BoxEntity findBoxEntityById(UUID id);
    void deleteBox(UUID id);
}
