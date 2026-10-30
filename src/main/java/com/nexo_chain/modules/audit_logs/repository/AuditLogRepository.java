package com.nexo_chain.modules.audit_logs.repository;

import com.nexo_chain.modules.audit_logs.entity.AuditLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AuditLogRepository
        extends JpaRepository<AuditLogEntity, UUID>, JpaSpecificationExecutor<AuditLogEntity> {

    @Modifying
    @Query("UPDATE AuditLogEntity a SET a.company = null WHERE a.company.id = :companyId")
    void detachCompany(@Param("companyId") UUID companyId);

    @Modifying
    @Query("UPDATE AuditLogEntity a SET a.user = null WHERE a.user.id = :userId")
    void detachUser(@Param("userId") UUID userId);
}
