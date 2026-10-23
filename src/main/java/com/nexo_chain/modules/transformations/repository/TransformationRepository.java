package com.nexo_chain.modules.transformations.repository;

import com.nexo_chain.modules.transformations.entity.TransformationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransformationRepository
        extends JpaRepository<TransformationEntity, UUID>, JpaSpecificationExecutor<TransformationEntity> {

    Optional<TransformationEntity> findByTransformationCode(String transformationCode);
}
