package com.nexo_chain.modules.transformation_outputs.repository;

import com.nexo_chain.modules.transformation_outputs.entity.TransformationOutputEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransformationOutputRepository extends JpaRepository<TransformationOutputEntity, UUID> {

    List<TransformationOutputEntity> findAllByTransformationId(UUID transformationId);

    List<TransformationOutputEntity> findAllByTransformationIdIn(Collection<UUID> transformationIds);

    List<TransformationOutputEntity> findAllByLotId(UUID lotId);

    Optional<TransformationOutputEntity> findByLotId(UUID lotId);
}
