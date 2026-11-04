package com.nexo_chain.modules.box_lots.repository;

import com.nexo_chain.modules.box_lots.entity.BoxLotEntity;
import com.nexo_chain.modules.box_lots.entity.BoxLotId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BoxLotRepository extends JpaRepository<BoxLotEntity, BoxLotId> {
    boolean existsByBoxId(UUID boxId);
    boolean existsByLotId(UUID lotId);

    long countByBoxId(UUID boxId);

    void deleteAllByBoxId(UUID boxId);
    void deleteAllByLotId(UUID lotId);
    List<BoxLotEntity> findAllByBoxId(UUID boxId);
    List<BoxLotEntity> findAllByLotId(UUID lotId);
}
