package com.nexo_chain.modules.lots.lot_status_changes.service;

import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.lot_status_changes.dto.CreateLotStatusChangeDTO;
import com.nexo_chain.modules.lots.lot_status_changes.dto.LotStatusChangeResponseDTO;
import com.nexo_chain.modules.lots.lot_status_changes.entity.LotStatusChangeEntity;
import com.nexo_chain.modules.lots.lot_status_changes.repository.LotStatusChangeRepository;
import com.nexo_chain.modules.lots.repository.LotRepository;
import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.modules.users.repository.UserRepository;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.security.CurrentUserService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@AllArgsConstructor
public class LotStatusChangeServiceImpl implements LotStatusChangeService {

    private final LotStatusChangeRepository lotStatusChangeRepository;
    private final LotRepository lotRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    @Override
    public PageResponse<LotStatusChangeResponseDTO> findStatusChanges(UUID lotId, int page, int size) {

        LotEntity lot = findLotOrThrow(lotId);
        currentUserService.assertCompanyAccess(lot.getOriginCompany().getId());

        Pageable pageable = PageRequest.of(page, size);
        Page<LotStatusChangeEntity> result =
                lotStatusChangeRepository.findByLotIdOrderByChangedAtDesc(lotId, pageable);

        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(LotStatusChangeResponseDTO::fromEntity)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Override
    @Transactional
    public LotStatusChangeResponseDTO changeStatus(UUID lotId, CreateLotStatusChangeDTO createLotStatusChangeDTO) {

        LotEntity lot = findLotOrThrow(lotId);
        currentUserService.assertCompanyAccess(lot.getOriginCompany().getId());

        if (lot.getStatus().equals(createLotStatusChangeDTO.toStatus())) {
            throw new ApplicationException(ErrorMessage.LOT_STATUS_UNCHANGED, lot.getStatus());
        }

        UUID currentUserId = currentUserService.getCurrentUserId();

        UserEntity changedBy = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.USER_NOT_FOUND_ID, currentUserId));

        LotStatusChangeEntity change = new LotStatusChangeEntity();
        change.setLot(lot);
        change.setFromStatus(lot.getStatus());
        change.setToStatus(createLotStatusChangeDTO.toStatus());
        change.setReason(createLotStatusChangeDTO.reason());
        change.setChangedBy(changedBy);

        LotStatusChangeEntity saved = lotStatusChangeRepository.saveAndFlush(change);

        lot.setStatus(createLotStatusChangeDTO.toStatus());
        lotRepository.saveAndFlush(lot);

        return LotStatusChangeResponseDTO.fromEntity(saved);
    }

    private LotEntity findLotOrThrow(UUID lotId) {
        return lotRepository.findById(lotId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.LOT_NOT_FOUND_ID, lotId));
    }
}
