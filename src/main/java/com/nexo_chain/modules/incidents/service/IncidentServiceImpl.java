package com.nexo_chain.modules.incidents.service;

import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.incidents.dto.CreateIncidentDTO;
import com.nexo_chain.modules.incidents.dto.IncidentResponseDTO;
import com.nexo_chain.modules.incidents.dto.IncidentSearchParams;
import com.nexo_chain.modules.incidents.dto.ResolveIncidentDTO;
import com.nexo_chain.modules.incidents.dto.UpdateIncidentDTO;
import com.nexo_chain.modules.incidents.entity.IncidentEntity;
import com.nexo_chain.modules.incidents.enums.IncidentSeverity;
import com.nexo_chain.modules.incidents.enums.IncidentStatus;
import com.nexo_chain.modules.incidents.enums.IncidentType;
import com.nexo_chain.modules.incidents.repository.IncidentRepository;
import com.nexo_chain.modules.incidents.repository.specifications.IncidentSpecifications;
import com.nexo_chain.modules.inventory.repository.InventoryBalanceRepository;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.repository.LotRepository;
import com.nexo_chain.modules.receipts.entity.ReceiptEntity;
import com.nexo_chain.modules.receipts.repository.ReceiptRepository;
import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import com.nexo_chain.modules.shipments.repository.ShipmentRepository;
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

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@AllArgsConstructor
public class IncidentServiceImpl implements IncidentService {

    private final IncidentRepository incidentRepository;
    private final CompanyRepository companyRepository;
    private final LotRepository lotRepository;
    private final ShipmentRepository shipmentRepository;
    private final ReceiptRepository receiptRepository;
    private final InventoryBalanceRepository inventoryBalanceRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public IncidentResponseDTO createIncident(CreateIncidentDTO createIncidentDTO) {

        UUID companyId = currentUserService.resolveCompanyId(createIncidentDTO.companyId());
        CompanyEntity company = findCompanyOrThrow(companyId);

        LotEntity lot = createIncidentDTO.lotId() != null
                ? findLotOrThrow(createIncidentDTO.lotId()) : null;
        ShipmentEntity shipment = createIncidentDTO.shipmentId() != null
                ? findShipmentOrThrow(createIncidentDTO.shipmentId()) : null;
        ReceiptEntity receipt = createIncidentDTO.receiptId() != null
                ? findReceiptOrThrow(createIncidentDTO.receiptId()) : null;

        validateTarget(createIncidentDTO.incidentType(), lot, shipment);
        assertReferencesVisible(companyId, lot, shipment, receipt);

        UUID currentUserId = currentUserService.getCurrentUserId();
        UserEntity reportedBy = findUserOrThrow(currentUserId);

        IncidentEntity incident = new IncidentEntity();
        incident.setIncidentCode(resolveCode(createIncidentDTO.incidentCode()));
        incident.setCompany(company);
        incident.setLot(lot);
        incident.setShipment(shipment);
        incident.setReceipt(receipt);
        incident.setReportedBy(reportedBy);
        incident.setAutomatic(false);
        incident.setIncidentType(createIncidentDTO.incidentType());
        incident.setSeverity(createIncidentDTO.severity());
        incident.setDescription(createIncidentDTO.description());
        incident.setStatus(IncidentStatus.OPEN);

        IncidentEntity saved = incidentRepository.saveAndFlush(incident);

        audit("INCIDENT_CREATED", saved, currentUserId, Map.of(
                "incidentCode", saved.getIncidentCode(),
                "type", saved.getIncidentType().name(),
                "severity", saved.getSeverity().name()
        ));

        return IncidentResponseDTO.fromEntity(saved);
    }

    @Override
    @Transactional
    public IncidentResponseDTO updateIncident(UUID id, UpdateIncidentDTO updateIncidentDTO) {

        IncidentEntity incident = findIncidentEntityById(id);
        currentUserService.assertCompanyAccess(incident.getCompany().getId());

        if (IncidentStatus.RESOLVED.equals(incident.getStatus())) {
            throw new ApplicationException(ErrorMessage.INCIDENT_ALREADY_RESOLVED, id);
        }

        if (updateIncidentDTO.severity() != null) {
            incident.setSeverity(updateIncidentDTO.severity());
        }

        if (updateIncidentDTO.description() != null && !updateIncidentDTO.description().isBlank()) {
            incident.setDescription(updateIncidentDTO.description());
        }

        if (updateIncidentDTO.status() != null) {
            if (IncidentStatus.RESOLVED.equals(updateIncidentDTO.status())) {
                resolveEntity(incident, updateIncidentDTO.resolution());
            } else {
                incident.setStatus(updateIncidentDTO.status());
            }
        }

        IncidentEntity saved = incidentRepository.saveAndFlush(incident);

        audit("INCIDENT_UPDATED", saved, currentUserService.getCurrentUserId(), Map.of(
                "status", saved.getStatus().name(),
                "severity", saved.getSeverity().name()
        ));

        return IncidentResponseDTO.fromEntity(saved);
    }

    @Override
    @Transactional
    public IncidentResponseDTO resolveIncident(UUID id, ResolveIncidentDTO resolveIncidentDTO) {

        IncidentEntity incident = findIncidentEntityById(id);
        currentUserService.assertCompanyAccess(incident.getCompany().getId());

        if (IncidentStatus.RESOLVED.equals(incident.getStatus())) {
            throw new ApplicationException(ErrorMessage.INCIDENT_ALREADY_RESOLVED, id);
        }

        resolveEntity(incident, resolveIncidentDTO.resolution());

        IncidentEntity saved = incidentRepository.saveAndFlush(incident);

        audit("INCIDENT_RESOLVED", saved, currentUserService.getCurrentUserId(), Map.of(
                "resolution", saved.getResolution()
        ));

        return IncidentResponseDTO.fromEntity(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public IncidentResponseDTO findIncidentById(UUID id) {

        IncidentEntity incident = findIncidentEntityById(id);
        currentUserService.assertCompanyAccess(incident.getCompany().getId());

        return IncidentResponseDTO.fromEntity(incident);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponseDTO> findAllIncidents(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<IncidentEntity> result = incidentRepository.findAll(allowedIncidentsSpecification(), pageable);

        return toPageResponse(result);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<IncidentResponseDTO> searchIncidents(IncidentSearchParams params) {

        Specification<IncidentEntity> spec = Specification
                .where(IncidentSpecifications.hasSearchTerm(params.searchTerm()))
                .and(IncidentSpecifications.hasStatus(params.status()))
                .and(IncidentSpecifications.hasSeverity(params.severity()))
                .and(IncidentSpecifications.hasType(params.type()))
                .and(IncidentSpecifications.hasLot(params.lotId()))
                .and(IncidentSpecifications.hasShipment(params.shipmentId()));

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(IncidentSpecifications.belongsToCompany(companyFilter));
        }

        Sort sort = Sort.by(
                params.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC,
                "createdAt"
        );

        Pageable pageable = PageRequest.of(params.page(), params.size(), sort);
        Page<IncidentEntity> result = incidentRepository.findAll(spec, pageable);

        return toPageResponse(result);
    }

    @Override
    @Transactional
    public IncidentResponseDTO createAutomaticIncident(
            CompanyEntity company,
            LotEntity lot,
            ShipmentEntity shipment,
            ReceiptEntity receipt,
            IncidentType incidentType,
            IncidentSeverity severity,
            String description,
            UUID reportedBy
    ) {

        UserEntity user = reportedBy != null ? findUserOrThrow(reportedBy) : null;

        IncidentEntity incident = new IncidentEntity();
        incident.setIncidentCode(resolveCode(null));
        incident.setCompany(company);
        incident.setLot(lot);
        incident.setShipment(shipment);
        incident.setReceipt(receipt);
        incident.setReportedBy(user);
        incident.setAutomatic(true);
        incident.setIncidentType(incidentType);
        incident.setSeverity(severity);
        incident.setDescription(description);
        incident.setStatus(IncidentStatus.OPEN);

        IncidentEntity saved = incidentRepository.saveAndFlush(incident);

        audit("INCIDENT_AUTO_CREATED", saved, reportedBy, Map.of(
                "incidentCode", saved.getIncidentCode(),
                "type", saved.getIncidentType().name(),
                "severity", saved.getSeverity().name()
        ));

        return IncidentResponseDTO.fromEntity(saved);
    }

    private void resolveEntity(IncidentEntity incident, String resolution) {

        if (resolution == null || resolution.isBlank()) {
            throw new ApplicationException(ErrorMessage.INCIDENT_RESOLUTION_REQUIRED, incident.getId());
        }

        incident.setResolution(resolution);
        incident.setResolvedBy(findUserOrThrow(currentUserService.getCurrentUserId()));
        incident.setResolvedAt(LocalDateTime.now());
        incident.setStatus(IncidentStatus.RESOLVED);
    }

    private void validateTarget(IncidentType type, LotEntity lot, ShipmentEntity shipment) {

        if (lot == null && shipment == null && !IncidentType.OTHER.equals(type)) {
            throw new ApplicationException(ErrorMessage.INCIDENT_TARGET_REQUIRED, type);
        }
    }

    private void assertReferencesVisible(UUID companyId, LotEntity lot, ShipmentEntity shipment,
                                         ReceiptEntity receipt) {

        if (currentUserService.isSuperAdmin()) {
            return;
        }

        if (lot != null) {
            boolean belongsToOrigin = lot.getOriginCompany().getId().equals(companyId);
            boolean hasBalance = inventoryBalanceRepository.existsByCompanyIdAndLotId(companyId, lot.getId());
            if (!belongsToOrigin && !hasBalance) {
                throw new ApplicationException(ErrorMessage.INCIDENT_INVALID_REFERENCE, lot.getId());
            }
        }

        if (shipment != null) {
            boolean visible = shipment.getOriginCompany().getId().equals(companyId)
                    || shipment.getDestinationCompany().getId().equals(companyId);
            if (!visible) {
                throw new ApplicationException(ErrorMessage.INCIDENT_INVALID_REFERENCE, shipment.getId());
            }
        }

        if (receipt != null) {
            ShipmentEntity receiptShipment = receipt.getShipment();
            boolean visible = receiptShipment.getOriginCompany().getId().equals(companyId)
                    || receiptShipment.getDestinationCompany().getId().equals(companyId);
            if (!visible) {
                throw new ApplicationException(ErrorMessage.INCIDENT_INVALID_REFERENCE, receipt.getId());
            }
        }
    }

    private Specification<IncidentEntity> allowedIncidentsSpecification() {

        Specification<IncidentEntity> spec =
                (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(IncidentSpecifications.belongsToCompany(companyFilter));
        }

        return spec;
    }

    private PageResponse<IncidentResponseDTO> toPageResponse(Page<IncidentEntity> result) {

        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(IncidentResponseDTO::fromEntity)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    private IncidentEntity findIncidentEntityById(UUID id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.INCIDENT_NOT_FOUND_ID, id));
    }

    private CompanyEntity findCompanyOrThrow(UUID id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.COMPANY_NOT_FOUND_ID, id));
    }

    private LotEntity findLotOrThrow(UUID id) {
        return lotRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.LOT_NOT_FOUND_ID, id));
    }

    private ShipmentEntity findShipmentOrThrow(UUID id) {
        return shipmentRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.SHIPMENT_NOT_FOUND_ID, id));
    }

    private ReceiptEntity findReceiptOrThrow(UUID id) {
        return receiptRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.RECEIPT_NOT_FOUND_ID, id));
    }

    private UserEntity findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.USER_NOT_FOUND_ID, id));
    }

    private String resolveCode(String requestedCode) {

        if (requestedCode != null && !requestedCode.isBlank()) {
            incidentRepository.findByIncidentCode(requestedCode).ifPresent(existing -> {
                throw new ApplicationException(ErrorMessage.INCIDENT_CODE_CONFLICT, requestedCode);
            });
            return requestedCode;
        }

        for (int attempt = 0; attempt < 5; attempt++) {
            String generated = "INC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            if (incidentRepository.findByIncidentCode(generated).isEmpty()) {
                return generated;
            }
        }

        throw new ApplicationException(ErrorMessage.INCIDENT_CODE_CONFLICT, "generated");
    }

    private void audit(String action, IncidentEntity incident, UUID userId, Map<String, Object> details) {
        auditLogService.record(
                action,
                "INCIDENT",
                incident.getId(),
                incident.getCompany() != null ? incident.getCompany().getId() : null,
                userId,
                details
        );
    }
}
