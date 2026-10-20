package com.nexo_chain.modules.pallet_boxes.service;

import com.nexo_chain.modules.boxes.entity.BoxEntity;
import com.nexo_chain.modules.boxes.repository.BoxRepository;
import com.nexo_chain.modules.pallets.entity.PalletEntity;
import com.nexo_chain.modules.pallet_boxes.dto.AssignBoxToPalletDTO;
import com.nexo_chain.modules.pallet_boxes.dto.PalletBoxResponseDTO;
import com.nexo_chain.modules.pallet_boxes.entity.PalletBoxEntity;
import com.nexo_chain.modules.pallet_boxes.repository.PalletBoxRepository;
import com.nexo_chain.modules.pallets.repository.PalletRepository;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import com.nexo_chain.shared.security.CurrentUserService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class PalletBoxServiceImpl implements PalletBoxService {

    private final PalletBoxRepository palletBoxRepository;
    private final BoxRepository boxRepository;
    private final PalletRepository palletRepository;
    private final CurrentUserService currentUserService;

    @Override
    public PalletBoxResponseDTO assignBoxToPallet(AssignBoxToPalletDTO assignBoxToPalletDTO) {

        BoxEntity box = findBoxOrThrow(assignBoxToPalletDTO.boxId());
        PalletEntity pallet = findPalletOrThrow(assignBoxToPalletDTO.palletId());

        currentUserService.assertCompanyAccess(box.getCompany().getId());
        currentUserService.assertCompanyAccess(pallet.getCompany().getId());

        if (!box.getCompany().getId().equals(pallet.getCompany().getId())) {
            throw new ApplicationException(
                    ErrorMessage.BOX_PALLET_DIFFERENT_COMPANY,
                    box.getId()
            );
        }

        if (palletBoxRepository.existsByBoxId(box.getId())) {
            throw new ApplicationException(ErrorMessage.BOX_ALREADY_IN_PALLET, box.getId());
        }

        PalletBoxEntity palletBox = new PalletBoxEntity();
        palletBox.setBox(box);
        palletBox.setPallet(pallet);

        return PalletBoxResponseDTO.fromEntity(palletBoxRepository.save(palletBox));
    }

    @Override
    public void removeBoxFromPallet(UUID boxId) {

        PalletBoxEntity palletBox = palletBoxRepository.findByBoxId(boxId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.PALLET_BOX_NOT_FOUND_ID, boxId));

        currentUserService.assertCompanyAccess(palletBox.getPallet().getCompany().getId());

        palletBoxRepository.deleteById(boxId);
    }

    @Override
    public PalletBoxResponseDTO findPalletBoxByBoxId(UUID boxId) {

        PalletBoxEntity palletBox = palletBoxRepository.findByBoxId(boxId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.PALLET_BOX_NOT_FOUND_ID, boxId));

        currentUserService.assertCompanyAccess(palletBox.getPallet().getCompany().getId());

        return PalletBoxResponseDTO.fromEntity(palletBox);
    }

    @Override
    public List<PalletBoxResponseDTO> findBoxesByPalletId(UUID palletId) {

        PalletEntity pallet = findPalletOrThrow(palletId);
        currentUserService.assertCompanyAccess(pallet.getCompany().getId());

        return palletBoxRepository.findAllByPalletId(palletId)
                .stream()
                .map(PalletBoxResponseDTO::fromEntity)
                .toList();
    }

    private BoxEntity findBoxOrThrow(UUID boxId) {
        return boxRepository.findById(boxId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.BOX_NOT_FOUND_ID, boxId));
    }

    private PalletEntity findPalletOrThrow(UUID palletId) {
        return palletRepository.findById(palletId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.PALLET_NOT_FOUND_ID, palletId));
    }
}
