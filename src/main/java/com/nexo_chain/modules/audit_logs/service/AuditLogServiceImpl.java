package com.nexo_chain.modules.audit_logs.service;

import com.nexo_chain.modules.audit_logs.dto.AuditLogResponseDTO;
import com.nexo_chain.modules.audit_logs.dto.AuditLogSearchParams;
import com.nexo_chain.modules.audit_logs.entity.AuditLogEntity;
import com.nexo_chain.modules.audit_logs.repository.AuditLogRepository;
import com.nexo_chain.modules.audit_logs.repository.specifications.AuditLogSpecifications;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.modules.users.repository.UserRepository;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.security.CurrentUserService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@AllArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    @Override
    @Transactional
    public void record(String action, String entityType, UUID entityId,
                       UUID companyId, UUID userId, Map<String, Object> details) {

        saveAuditLog(action, entityType, entityId, companyId, userId, details);
    }

    @Override
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    public void recordFailure(String action, String entityType, UUID entityId,
                              UUID companyId, UUID userId, Map<String, Object> details) {

        saveAuditLog(action, entityType, entityId, companyId, userId, details);
    }

    private void saveAuditLog(String action, String entityType, UUID entityId,
                              UUID companyId, UUID userId, Map<String, Object> details) {

        AuditLogEntity log = new AuditLogEntity();
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setDetails(details != null ? details : Map.of());

        if (companyId != null) {
            CompanyEntity company = companyRepository.findById(companyId).orElse(null);
            log.setCompany(company);
        }

        if (userId != null) {
            UserEntity user = userRepository.findById(userId).orElse(null);
            log.setUser(user);
        }

        auditLogRepository.save(log);
    }

    @Override
    @Transactional(readOnly = true)
    public AuditLogResponseDTO findAuditLogById(UUID id) {

        AuditLogEntity log = auditLogRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.AUDIT_LOG_NOT_FOUND_ID, id));

        assertCompanyAccess(log.getCompany() != null ? log.getCompany().getId() : null);

        return AuditLogResponseDTO.fromEntity(log);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLogResponseDTO> findAllAuditLogs(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<AuditLogEntity> result = auditLogRepository.findAll(allowedAuditLogsSpecification(), pageable);

        return toPageResponse(result);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLogResponseDTO> searchAuditLogs(AuditLogSearchParams params) {

        Specification<AuditLogEntity> spec = Specification
                .where(AuditLogSpecifications.hasSearchTerm(params.searchTerm()))
                .and(AuditLogSpecifications.hasAction(params.action()))
                .and(AuditLogSpecifications.hasEntityType(params.entityType()))
                .and(AuditLogSpecifications.hasEntityId(params.entityId()));

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(AuditLogSpecifications.belongsToCompany(companyFilter));
        } else if (params.companyId() != null) {
            spec = spec.and(AuditLogSpecifications.belongsToCompany(params.companyId()));
        }

        Sort sort = Sort.by(
                params.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC,
                "createdAt"
        );

        Pageable pageable = PageRequest.of(params.page(), params.size(), sort);
        Page<AuditLogEntity> result = auditLogRepository.findAll(spec, pageable);

        return toPageResponse(result);
    }

    private Specification<AuditLogEntity> allowedAuditLogsSpecification() {

        Specification<AuditLogEntity> spec =
                (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(AuditLogSpecifications.belongsToCompany(companyFilter));
        }

        return spec;
    }

    private void assertCompanyAccess(UUID companyId) {
        if (companyId != null) {
            currentUserService.assertCompanyAccess(companyId);
        }
    }

    private PageResponse<AuditLogResponseDTO> toPageResponse(Page<AuditLogEntity> result) {

        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(AuditLogResponseDTO::fromEntity)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }
}
