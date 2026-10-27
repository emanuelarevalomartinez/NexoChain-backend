package com.nexo_chain.modules.lots.repository;

import com.nexo_chain.modules.lots.entity.LotEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LotRepository extends JpaRepository<LotEntity, UUID>, JpaSpecificationExecutor<LotEntity> {

    Optional<LotEntity> findByOriginCompanyIdAndLotCode(UUID originCompanyId, String lotCode);

    Optional<LotEntity> findByQrToken(UUID qrToken);

    boolean existsByProductId(UUID productId);

    boolean existsByOriginCompanyId(UUID companyId);
}
