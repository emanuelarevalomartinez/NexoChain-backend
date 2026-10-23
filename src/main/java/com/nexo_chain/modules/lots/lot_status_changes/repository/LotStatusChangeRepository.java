package com.nexo_chain.modules.lots.lot_status_changes.repository;

import com.nexo_chain.modules.lots.lot_status_changes.entity.LotStatusChangeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LotStatusChangeRepository extends JpaRepository<LotStatusChangeEntity, UUID> {

    Page<LotStatusChangeEntity> findByLotIdOrderByChangedAtDesc(UUID lotId, Pageable pageable);

    List<LotStatusChangeEntity> findAllByLotIdOrderByChangedAtDesc(UUID lotId);
}
