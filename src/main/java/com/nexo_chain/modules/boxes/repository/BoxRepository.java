package com.nexo_chain.modules.boxes.repository;

import com.nexo_chain.modules.boxes.entity.BoxEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface BoxRepository extends JpaRepository<BoxEntity, UUID>, JpaSpecificationExecutor<BoxEntity> {

    Optional<BoxEntity> findByBoxCode(String boxCode);

    Optional<BoxEntity> findByQrToken(UUID qrToken);
}
