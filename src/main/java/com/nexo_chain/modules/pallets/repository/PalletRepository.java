package com.nexo_chain.modules.pallets.repository;

import com.nexo_chain.modules.pallets.entity.PalletEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PalletRepository extends JpaRepository<PalletEntity, UUID>, JpaSpecificationExecutor<PalletEntity> {

    Optional<PalletEntity> findByPalletCode(String palletCode);

    Optional<PalletEntity> findByQrToken(UUID qrToken);
}
