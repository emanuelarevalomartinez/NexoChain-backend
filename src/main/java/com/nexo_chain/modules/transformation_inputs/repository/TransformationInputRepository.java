package com.nexo_chain.modules.transformation_inputs.repository;

import com.nexo_chain.modules.transformation_inputs.entity.TransformationInputEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransformationInputRepository extends JpaRepository<TransformationInputEntity, UUID> {

    List<TransformationInputEntity> findAllByTransformationId(UUID transformationId);

    List<TransformationInputEntity> findAllByTransformationIdIn(Collection<UUID> transformationIds);

    List<TransformationInputEntity> findAllByLotId(UUID lotId);

    boolean existsByTransformationIdAndLotId(UUID transformationId, UUID lotId);
}
