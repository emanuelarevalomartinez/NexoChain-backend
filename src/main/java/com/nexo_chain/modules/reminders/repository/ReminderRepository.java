package com.nexo_chain.modules.reminders.repository;

import com.nexo_chain.modules.reminders.entity.ReminderEntity;
import com.nexo_chain.modules.reminders.enums.ReminderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReminderRepository
        extends JpaRepository<ReminderEntity, UUID>, JpaSpecificationExecutor<ReminderEntity> {

    Optional<ReminderEntity> findByUserIdAndDedupKey(UUID userId, String dedupKey);

    boolean existsByUserIdAndDedupKey(UUID userId, String dedupKey);

    long countByUserIdAndStatus(UUID userId, ReminderStatus status);

    java.util.List<ReminderEntity> findAllByUserIdAndStatus(UUID userId, ReminderStatus status);
}
