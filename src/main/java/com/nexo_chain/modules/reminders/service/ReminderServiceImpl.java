package com.nexo_chain.modules.reminders.service;

import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.incidents.entity.IncidentEntity;
import com.nexo_chain.modules.incidents.enums.IncidentSeverity;
import com.nexo_chain.modules.incidents.enums.IncidentStatus;
import com.nexo_chain.modules.incidents.repository.IncidentRepository;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.enums.LotStatus;
import com.nexo_chain.modules.lots.repository.LotRepository;
import com.nexo_chain.modules.reminders.dto.ReminderGenerationResponseDTO;
import com.nexo_chain.modules.reminders.dto.ReminderResponseDTO;
import com.nexo_chain.modules.reminders.dto.ReminderSearchParams;
import com.nexo_chain.modules.reminders.entity.ReminderEntity;
import com.nexo_chain.modules.reminders.enums.ReminderPriority;
import com.nexo_chain.modules.reminders.enums.ReminderStatus;
import com.nexo_chain.modules.reminders.enums.ReminderType;
import com.nexo_chain.modules.reminders.repository.ReminderRepository;
import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import com.nexo_chain.modules.shipments.enums.ShipmentStatus;
import com.nexo_chain.modules.shipments.repository.ShipmentRepository;
import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.modules.users.enums.UserRole;
import com.nexo_chain.modules.users.repository.UserRepository;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.security.CurrentUserService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ReminderServiceImpl implements ReminderService {

    private final ZoneId zone;
    private final int pendingReceiptDays;
    private final int staleDraftDays;
    private final int expiringDays;

    private final ReminderRepository reminderRepository;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final ShipmentRepository shipmentRepository;
    private final IncidentRepository incidentRepository;
    private final LotRepository lotRepository;
    private final CurrentUserService currentUserService;
    private final AuditLogService auditLogService;

    public ReminderServiceImpl(
            ReminderRepository reminderRepository,
            UserRepository userRepository,
            CompanyRepository companyRepository,
            ShipmentRepository shipmentRepository,
            IncidentRepository incidentRepository,
            LotRepository lotRepository,
            CurrentUserService currentUserService,
            AuditLogService auditLogService,
            @Value("${app.reminders.zone:America/Havana}") String reminderZone,
            @Value("${app.reminders.pending-receipt-days:2}") int pendingReceiptDays,
            @Value("${app.reminders.stale-draft-days:3}") int staleDraftDays,
            @Value("${app.reminders.expiring-days:7}") int expiringDays
    ) {
        this.reminderRepository = reminderRepository;
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.shipmentRepository = shipmentRepository;
        this.incidentRepository = incidentRepository;
        this.lotRepository = lotRepository;
        this.currentUserService = currentUserService;
        this.auditLogService = auditLogService;
        this.zone = ZoneId.of(reminderZone);
        this.pendingReceiptDays = pendingReceiptDays;
        this.staleDraftDays = staleDraftDays;
        this.expiringDays = expiringDays;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReminderResponseDTO> findMyReminders(
            int page,
            int size,
            boolean ascending,
            ReminderStatus status,
            ReminderType type,
            ReminderPriority priority,
            LocalDate from,
            LocalDate to
    ) {

        UUID currentUserId = currentUserService.getCurrentUserId();

        Specification<ReminderEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("user").get("id"), currentUserId));

            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }
            if (type != null) {
                predicates.add(criteriaBuilder.equal(root.get("reminderType"), type));
            }
            if (priority != null) {
                predicates.add(criteriaBuilder.equal(root.get("priority"), priority));
            }
            if (from != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("generatedFor"), from));
            }
            if (to != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("generatedFor"), to));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = Sort.by(
                ascending ? Sort.Direction.ASC : Sort.Direction.DESC,
                "createdAt"
        );

        Page<ReminderEntity> result = reminderRepository.findAll(spec, PageRequest.of(page, size, sort));

        return toPageResponse(result);
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread() {
        return reminderRepository.countByUserIdAndStatus(
                currentUserService.getCurrentUserId(),
                ReminderStatus.PENDING
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ReminderResponseDTO findReminderById(UUID id) {

        ReminderEntity reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.REMINDER_NOT_FOUND_ID, id));

        assertReminderAccess(reminder);

        return ReminderResponseDTO.fromEntity(reminder);
    }

    @Override
    @Transactional
    public void markAsRead(UUID id) {

        ReminderEntity reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.REMINDER_NOT_FOUND_ID, id));

        assertReminderAccess(reminder);

        reminder.setStatus(ReminderStatus.READ);
        reminder.setReadAt(LocalDateTime.now(zone));
        reminderRepository.save(reminder);
    }

    @Override
    @Transactional
    public void dismiss(UUID id) {

        ReminderEntity reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.REMINDER_NOT_FOUND_ID, id));

        assertReminderAccess(reminder);

        reminder.setStatus(ReminderStatus.DISMISSED);
        reminder.setDismissedAt(LocalDateTime.now(zone));
        reminderRepository.save(reminder);
    }

    @Override
    @Transactional
    public void markAllAsRead() {

        UUID currentUserId = currentUserService.getCurrentUserId();
        List<ReminderEntity> pending = reminderRepository.findAllByUserIdAndStatus(currentUserId, ReminderStatus.PENDING);

        LocalDateTime now = LocalDateTime.now(zone);

        for (ReminderEntity reminder : pending) {
            reminder.setStatus(ReminderStatus.READ);
            reminder.setReadAt(now);
        }

        reminderRepository.saveAll(pending);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReminderResponseDTO> searchReminders(ReminderSearchParams params) {

        if (!currentUserService.isSuperAdmin() && !UserRole.ADMIN.equals(currentUserService.getCurrentRole())) {
            throw new ApplicationException(ErrorMessage.ACCESS_DENIED, params);
        }

        UUID requestedCompanyId = params.companyId();
        UUID userId = params.userId();
        UUID resolvedCompanyId = requestedCompanyId;

        if (!currentUserService.isSuperAdmin()) {
            UUID currentCompanyId = currentUserService.requireCurrentCompanyId();

            if (resolvedCompanyId != null) {
                currentUserService.assertCompanyAccess(resolvedCompanyId);
            } else {
                resolvedCompanyId = currentCompanyId;
            }

            if (userId != null) {
                UserEntity targetUser = userRepository.findById(userId)
                        .orElseThrow(() -> new ApplicationException(ErrorMessage.USER_NOT_FOUND_ID, userId));
                currentUserService.assertCompanyAccess(targetUser.getCompany() != null ? targetUser.getCompany().getId() : null);
            }
        }

        final UUID companyFilter = resolvedCompanyId;

        Specification<ReminderEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (userId != null) {
                predicates.add(criteriaBuilder.equal(root.get("user").get("id"), userId));
            }
            if (params.status() != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), params.status()));
            }
            if (params.type() != null) {
                predicates.add(criteriaBuilder.equal(root.get("reminderType"), params.type()));
            }
            if (params.priority() != null) {
                predicates.add(criteriaBuilder.equal(root.get("priority"), params.priority()));
            }
            if (params.from() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("generatedFor"), params.from()));
            }
            if (params.to() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("generatedFor"), params.to()));
            }
            if (companyFilter != null) {
                predicates.add(criteriaBuilder.equal(root.get("company").get("id"), companyFilter));
            }

            if (predicates.isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = Sort.by(
                params.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC,
                "createdAt"
        );

        Page<ReminderEntity> result = reminderRepository.findAll(
                spec,
                PageRequest.of(params.page(), params.size(), sort)
        );

        return toPageResponse(result);
    }

    @Override
    @Transactional
    public ReminderGenerationResponseDTO generateReminders() {

        LocalDate today = LocalDate.now(zone);
        LocalDateTime now = LocalDateTime.now(zone);
        LocalDateTime pendingThreshold = now.minusDays(pendingReceiptDays);
        LocalDateTime staleDraftThreshold = now.minusDays(staleDraftDays);
        LocalDate expiryEnd = today.plusDays(expiringDays);

        List<UserEntity> users = userRepository.findAllByActiveTrue();

        int usersProcessed = 0;
        int generated = 0;
        int skipped = 0;

        Map<UUID, CompanyReminderData> companyDataCache = new HashMap<>();

        for (UserEntity user : users) {
            UUID companyId = user.getCompany() != null ? user.getCompany().getId() : null;

            CompanyReminderData data = companyDataCache.computeIfAbsent(
                    companyId,
                    id -> loadCompanyData(id, pendingThreshold, staleDraftThreshold, today, expiryEnd)
            );

            List<DraftReminder> drafts = buildDrafts(user.getRole(), data);

            for (DraftReminder draft : drafts) {
                String dedupKey = draft.type().name() + ":" + today;

                if (reminderRepository.existsByUserIdAndDedupKey(user.getId(), dedupKey)) {
                    skipped++;
                    continue;
                }

                ReminderEntity reminder = new ReminderEntity();
                reminder.setUser(user);
                reminder.setCompany(user.getCompany());
                reminder.setReminderType(draft.type());
                reminder.setPriority(draft.priority());
                reminder.setStatus(ReminderStatus.PENDING);
                reminder.setTitle(draft.title());
                reminder.setMessage(draft.message());
                reminder.setReferenceType(draft.referenceType());
                reminder.setReferenceId(draft.referenceId());
                reminder.setGeneratedFor(today);
                reminder.setDedupKey(dedupKey);

                reminderRepository.save(reminder);
                generated++;
            }

            usersProcessed++;
        }

        auditLogService.record(
                "REMINDERS_GENERATED",
                "REMINDER",
                null,
                null,
                null,
                Map.of(
                        "generatedFor", today.toString(),
                        "usersProcessed", usersProcessed,
                        "remindersGenerated", generated,
                        "remindersSkipped", skipped
                )
        );

        return new ReminderGenerationResponseDTO(today, usersProcessed, generated, skipped);
    }

    private CompanyReminderData loadCompanyData(
            UUID companyId,
            LocalDateTime pendingThreshold,
            LocalDateTime staleDraftThreshold,
            LocalDate today,
            LocalDate expiryEnd
    ) {

        boolean global = companyId == null;

        long inactiveCompanies = global ? countInactiveCompanies() : 0;

        long pendingReceipts = countPendingReceipts(companyId, pendingThreshold);
        long staleDrafts = countStaleDrafts(companyId, staleDraftThreshold);
        long discrepancyShipments = countDiscrepancyShipments(companyId);
        long openIncidents = countOpenIncidents(companyId);
        long criticalIncidents = countCriticalOpenIncidents(companyId);
        long blockedLots = countBlockedLots(companyId);
        long expiringLots = countExpiringLots(companyId, today, expiryEnd);
        long inactiveUsers = global ? countInactiveUsers(null) : countInactiveUsers(companyId);

        return new CompanyReminderData(
                inactiveCompanies,
                pendingReceipts,
                staleDrafts,
                discrepancyShipments,
                openIncidents,
                criticalIncidents,
                blockedLots,
                expiringLots,
                inactiveUsers
        );
    }

    private long countInactiveCompanies() {
        Specification<CompanyEntity> spec = (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("status"), com.nexo_chain.modules.companies.enums.CompanyStatus.INACTIVE);
        return companyRepository.count(spec);
    }

    private long countPendingReceipts(UUID companyId, LocalDateTime threshold) {
        Specification<ShipmentEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("status").in(ShipmentStatus.DISPATCHED, ShipmentStatus.PARTIALLY_RECEIVED));
            if (companyId != null) {
                predicates.add(criteriaBuilder.equal(root.get("destinationCompany").get("id"), companyId));
            }
            predicates.add(criteriaBuilder.lessThan(root.get("dispatchedAt"), threshold));
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return shipmentRepository.count(spec);
    }

    private long countStaleDrafts(UUID companyId, LocalDateTime threshold) {
        Specification<ShipmentEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("status"), ShipmentStatus.DRAFT));
            if (companyId != null) {
                predicates.add(criteriaBuilder.equal(root.get("originCompany").get("id"), companyId));
            }
            predicates.add(criteriaBuilder.lessThan(root.get("createdAt"), threshold));
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return shipmentRepository.count(spec);
    }

    private long countDiscrepancyShipments(UUID companyId) {
        Specification<ShipmentEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("status"), ShipmentStatus.DISCREPANCY));
            if (companyId != null) {
                predicates.add(criteriaBuilder.equal(root.get("destinationCompany").get("id"), companyId));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return shipmentRepository.count(spec);
    }

    private long countOpenIncidents(UUID companyId) {
        Specification<IncidentEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("status").in(IncidentStatus.OPEN, IncidentStatus.IN_PROGRESS));
            if (companyId != null) {
                predicates.add(criteriaBuilder.equal(root.get("company").get("id"), companyId));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return incidentRepository.count(spec);
    }

    private long countCriticalOpenIncidents(UUID companyId) {
        Specification<IncidentEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("status").in(IncidentStatus.OPEN, IncidentStatus.IN_PROGRESS));
            predicates.add(root.get("severity").in(IncidentSeverity.HIGH, IncidentSeverity.CRITICAL));
            if (companyId != null) {
                predicates.add(criteriaBuilder.equal(root.get("company").get("id"), companyId));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return incidentRepository.count(spec);
    }

    private long countBlockedLots(UUID companyId) {
        Specification<LotEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(root.get("status").in(LotStatus.BLOCKED, LotStatus.RECALLED));
            if (companyId != null) {
                predicates.add(criteriaBuilder.equal(root.get("originCompany").get("id"), companyId));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return lotRepository.count(spec);
    }

    private long countExpiringLots(UUID companyId, LocalDate today, LocalDate expiryEnd) {
        Specification<LotEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("status"), LotStatus.ACTIVE));
            predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("expirationDate"), today));
            predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("expirationDate"), expiryEnd));
            if (companyId != null) {
                predicates.add(criteriaBuilder.equal(root.get("originCompany").get("id"), companyId));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return lotRepository.count(spec);
    }

    private long countInactiveUsers(UUID companyId) {
        Specification<UserEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isFalse(root.get("active")));
            if (companyId != null) {
                predicates.add(criteriaBuilder.equal(root.get("company").get("id"), companyId));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return userRepository.count(spec);
    }

    private List<DraftReminder> buildDrafts(UserRole role, CompanyReminderData data) {
        List<DraftReminder> drafts = new ArrayList<>();

        if (role == UserRole.SUPER_ADMIN) {
            if (data.inactiveCompanies > 0) {
                drafts.add(new DraftReminder(
                        ReminderType.INACTIVE_COMPANIES,
                        ReminderPriority.HIGH,
                        "Compañías pendientes de activación",
                        "Hay " + data.inactiveCompanies + " compañías inactivas pendientes de activación.",
                        null,
                        null
                ));
            }
            if (data.openIncidents > 0) {
                drafts.add(new DraftReminder(
                        ReminderType.OPEN_INCIDENTS,
                        data.criticalIncidents > 0 ? ReminderPriority.HIGH : ReminderPriority.MEDIUM,
                        "Incidencias abiertas en la plataforma",
                        "Hay " + data.openIncidents + " incidencias abiertas en la plataforma.",
                        null,
                        null
                ));
            }
        }

        if (role == UserRole.ADMIN || role == UserRole.MANAGER || role == UserRole.OPERATOR) {
            if (data.pendingReceipts > 0) {
                drafts.add(new DraftReminder(
                        ReminderType.PENDING_RECEIPTS,
                        data.pendingReceipts > 5 ? ReminderPriority.HIGH : ReminderPriority.MEDIUM,
                        "Recepciones pendientes",
                        "Tienes " + data.pendingReceipts + " envíos pendientes de recepción.",
                        null,
                        null
                ));
            }
            if (data.blockedLots > 0) {
                drafts.add(new DraftReminder(
                        ReminderType.BLOCKED_LOTS,
                        ReminderPriority.MEDIUM,
                        "Lotes bloqueados o retirados",
                        "Hay " + data.blockedLots + " lotes bloqueados o retirados en tu compañía.",
                        null,
                        null
                ));
            }
            if (data.expiringLots > 0) {
                drafts.add(new DraftReminder(
                        ReminderType.EXPIRING_LOTS,
                        ReminderPriority.MEDIUM,
                        "Lotes próximos a vencer",
                        "Hay " + data.expiringLots + " lotes activos que vencen en los próximos " + expiringDays + " días.",
                        null,
                        null
                ));
            }
            if (data.openIncidents > 0) {
                drafts.add(new DraftReminder(
                        ReminderType.OPEN_INCIDENTS,
                        data.criticalIncidents > 0 ? ReminderPriority.HIGH : ReminderPriority.MEDIUM,
                        "Incidencias abiertas",
                        "Hay " + data.openIncidents + " incidencias abiertas en tu compañía.",
                        null,
                        null
                ));
            }
        }

        if (role == UserRole.ADMIN || role == UserRole.MANAGER) {
            if (data.discrepancyShipments > 0) {
                drafts.add(new DraftReminder(
                        ReminderType.SHIPMENT_DISCREPANCIES,
                        ReminderPriority.HIGH,
                        "Envíos con discrepancia",
                        "Hay " + data.discrepancyShipments + " envíos marcados con discrepancia.",
                        null,
                        null
                ));
            }
            if (data.staleDrafts > 0) {
                drafts.add(new DraftReminder(
                        ReminderType.STALE_DRAFT_SHIPMENTS,
                        ReminderPriority.LOW,
                        "Borradores de envío antiguos",
                        "Hay " + data.staleDrafts + " envíos en borrador sin despachar por más de " + staleDraftDays + " días.",
                        null,
                        null
                ));
            }
        }

        if (role == UserRole.ADMIN) {
            if (data.inactiveUsers > 0) {
                drafts.add(new DraftReminder(
                        ReminderType.INACTIVE_USERS,
                        ReminderPriority.MEDIUM,
                        "Usuarios inactivos",
                        "Hay " + data.inactiveUsers + " usuarios inactivos en tu compañía.",
                        null,
                        null
                ));
            }
        }

        return drafts;
    }

    private void assertReminderAccess(ReminderEntity reminder) {
        if (currentUserService.isSuperAdmin()) {
            return;
        }

        if (reminder.getUser() != null && reminder.getUser().getId().equals(currentUserService.getCurrentUserId())) {
            return;
        }

        if (UserRole.ADMIN.equals(currentUserService.getCurrentRole())
                && reminder.getCompany() != null
                && reminder.getCompany().getId().equals(currentUserService.getCurrentCompanyId())) {
            return;
        }

        throw new ApplicationException(ErrorMessage.ACCESS_DENIED, reminder.getId());
    }

    private PageResponse<ReminderResponseDTO> toPageResponse(Page<ReminderEntity> result) {
        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(ReminderResponseDTO::fromEntity)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    private record CompanyReminderData(
            long inactiveCompanies,
            long pendingReceipts,
            long staleDrafts,
            long discrepancyShipments,
            long openIncidents,
            long criticalIncidents,
            long blockedLots,
            long expiringLots,
            long inactiveUsers
    ) {
    }

    private record DraftReminder(
            ReminderType type,
            ReminderPriority priority,
            String title,
            String message,
            String referenceType,
            UUID referenceId
    ) {
    }
}
