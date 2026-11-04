package com.nexo_chain.modules.pallet_boxes.repository;

import com.nexo_chain.modules.pallet_boxes.entity.PalletBoxEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PalletBoxRepository extends JpaRepository<PalletBoxEntity, UUID> {

    boolean existsByPalletId(UUID palletId);

    long countByPalletId(UUID palletId);

    boolean existsByBoxId(UUID boxId);

    void deleteAllByBoxId(UUID boxId);
    void deleteAllByPalletId(UUID palletId);

    Optional<PalletBoxEntity> findByBoxId(UUID boxId);

    List<PalletBoxEntity> findAllByPalletId(UUID palletId);
}
