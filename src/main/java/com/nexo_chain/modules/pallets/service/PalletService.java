package com.nexo_chain.modules.pallets.service;

import com.nexo_chain.modules.pallets.dto.*;
import com.nexo_chain.modules.pallets.entity.PalletEntity;
import com.nexo_chain.shared.response.PageResponse;

import java.util.UUID;

public interface PalletService {
    PalletResponseDTO createPallet(CreatePalletDTO createPalletDTO);
    PalletResponseDTO updatePallet(UUID id, UpdatePalletDTO updatePalletDTO);
    PageResponse<PalletResponseDTO> findAllPallets(int page, int size);
    PageResponse<PalletResponseDTO> searchPallets(PalletSearchParams params);
    PalletResponseDTO findPalletById(UUID id);
    PalletEntity findPalletEntityById(UUID id);
    void deletePallet(UUID id);
}
