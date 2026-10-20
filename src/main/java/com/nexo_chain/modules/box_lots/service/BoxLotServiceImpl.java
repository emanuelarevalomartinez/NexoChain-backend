package com.nexo_chain.modules.box_lots.service;

import com.nexo_chain.modules.box_lots.dto.BoxLotResponseDTO;
import com.nexo_chain.modules.box_lots.dto.CreateBoxLotDTO;
import com.nexo_chain.modules.box_lots.dto.UpdateBoxLotDTO;
import com.nexo_chain.modules.box_lots.entity.BoxLotEntity;
import com.nexo_chain.modules.box_lots.entity.BoxLotId;
import com.nexo_chain.modules.box_lots.repository.BoxLotRepository;
import com.nexo_chain.modules.boxes.entity.BoxEntity;
import com.nexo_chain.modules.boxes.repository.BoxRepository;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.repository.LotRepository;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import com.nexo_chain.shared.security.CurrentUserService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class BoxLotServiceImpl implements BoxLotService {

    private final BoxLotRepository boxLotRepository;
    private final BoxRepository boxRepository;
    private final LotRepository lotRepository;
    private final CurrentUserService currentUserService;

    @Override
    public BoxLotResponseDTO createBoxLot(CreateBoxLotDTO createBoxLotDTO) {

        BoxEntity box = findBoxOrThrow(createBoxLotDTO.boxId());
        LotEntity lot = findLotOrThrow(createBoxLotDTO.lotId());

        currentUserService.assertCompanyAccess(box.getCompany().getId());
        currentUserService.assertCompanyAccess(lot.getOriginCompany().getId());

        if (!box.getCompany().getId().equals(lot.getOriginCompany().getId())) {
            throw new ApplicationException(ErrorMessage.BOX_LOT_DIFFERENT_COMPANY, box.getId());
        }

        BoxLotId id = new BoxLotId(box.getId(), lot.getId());

        if (boxLotRepository.existsById(id)) {
            throw new ApplicationException(ErrorMessage.BOX_LOT_CONFLICT, lot.getId());
        }

        BoxLotEntity boxLot = new BoxLotEntity();
        boxLot.setId(id);
        boxLot.setBox(box);
        boxLot.setLot(lot);
        boxLot.setQuantity(createBoxLotDTO.quantity());

        return BoxLotResponseDTO.fromEntity(boxLotRepository.save(boxLot));
    }

    @Override
    public BoxLotResponseDTO updateBoxLot(UUID boxId, UUID lotId, UpdateBoxLotDTO updateBoxLotDTO) {

        BoxLotEntity boxLot = findBoxLotOrThrow(boxId, lotId);
        currentUserService.assertCompanyAccess(boxLot.getBox().getCompany().getId());

        boxLot.setQuantity(updateBoxLotDTO.quantity());

        return BoxLotResponseDTO.fromEntity(boxLotRepository.save(boxLot));
    }

    @Override
    public void deleteBoxLot(UUID boxId, UUID lotId) {

        BoxLotEntity boxLot = findBoxLotOrThrow(boxId, lotId);
        currentUserService.assertCompanyAccess(boxLot.getBox().getCompany().getId());

        boxLotRepository.deleteById(new BoxLotId(boxId, lotId));
    }

    @Override
    public List<BoxLotResponseDTO> findLotsByBoxId(UUID boxId) {

        BoxEntity box = findBoxOrThrow(boxId);
        currentUserService.assertCompanyAccess(box.getCompany().getId());

        return boxLotRepository.findAllByBoxId(boxId)
                .stream()
                .map(BoxLotResponseDTO::fromEntity)
                .toList();
    }

    @Override
    public List<BoxLotResponseDTO> findBoxesByLotId(UUID lotId) {

        LotEntity lot = findLotOrThrow(lotId);
        currentUserService.assertCompanyAccess(lot.getOriginCompany().getId());

        return boxLotRepository.findAllByLotId(lotId)
                .stream()
                .map(BoxLotResponseDTO::fromEntity)
                .toList();
    }

    private BoxLotEntity findBoxLotOrThrow(UUID boxId, UUID lotId) {
        return boxLotRepository.findById(new BoxLotId(boxId, lotId))
                .orElseThrow(() -> new ApplicationException(ErrorMessage.BOX_LOT_NOT_FOUND_ID, lotId));
    }

    private BoxEntity findBoxOrThrow(UUID boxId) {
        return boxRepository.findById(boxId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.BOX_NOT_FOUND_ID, boxId));
    }

    private LotEntity findLotOrThrow(UUID lotId) {
        return lotRepository.findById(lotId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.LOT_NOT_FOUND_ID, lotId));
    }
}
