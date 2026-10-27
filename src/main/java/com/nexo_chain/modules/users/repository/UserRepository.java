package com.nexo_chain.modules.users.repository;

import com.nexo_chain.modules.users.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID>, JpaSpecificationExecutor<UserEntity> {

    Optional<UserEntity> findByFullName(String username);
    Optional<UserEntity> findByEmail(String email);

    boolean existsByCompanyId(UUID companyId);

    List<UserEntity> findAllByActiveTrue();

    @Query("SELECT u FROM UserEntity u")
    Page<UserEntity> findAllUsersPaged(Pageable pageable);

}
