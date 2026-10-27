package com.nexo_chain.modules.metrics.service;

import com.nexo_chain.modules.audit_logs.entity.AuditLogEntity;
import com.nexo_chain.modules.audit_logs.repository.AuditLogRepository;
import com.nexo_chain.modules.boxes.entity.BoxEntity;
import com.nexo_chain.modules.boxes.repository.BoxRepository;
import com.nexo_chain.modules.categories.entity.CategoryEntity;
import com.nexo_chain.modules.categories.repository.CategoryRepository;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.enums.CompanyStatus;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.incidents.entity.IncidentEntity;
import com.nexo_chain.modules.incidents.enums.IncidentSeverity;
import com.nexo_chain.modules.incidents.enums.IncidentStatus;
import com.nexo_chain.modules.incidents.repository.IncidentRepository;
import com.nexo_chain.modules.inventory.entity.InventoryBalanceEntity;
import com.nexo_chain.modules.inventory.entity.InventoryMovementEntity;
import com.nexo_chain.modules.inventory.repository.InventoryBalanceRepository;
import com.nexo_chain.modules.inventory.repository.InventoryMovementRepository;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.enums.LotStatus;
import com.nexo_chain.modules.lots.repository.LotRepository;
import com.nexo_chain.modules.metrics.dto.MetricsOverviewDTO;
import com.nexo_chain.modules.metrics.dto.MetricsTrendPointDTO;
import com.nexo_chain.modules.pallets.entity.PalletEntity;
import com.nexo_chain.modules.pallets.repository.PalletRepository;
import com.nexo_chain.modules.products.entity.ProductEntity;
import com.nexo_chain.modules.products.repository.ProductRepository;
import com.nexo_chain.modules.receipts.entity.ReceiptEntity;
import com.nexo_chain.modules.receipts.repository.ReceiptRepository;
import com.nexo_chain.modules.reminders.entity.ReminderEntity;
import com.nexo_chain.modules.reminders.enums.ReminderStatus;
import com.nexo_chain.modules.reminders.repository.ReminderRepository;
import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import com.nexo_chain.modules.shipments.enums.ShipmentStatus;
import com.nexo_chain.modules.shipments.repository.ShipmentRepository;
import com.nexo_chain.modules.transformations.entity.TransformationEntity;
import com.nexo_chain.modules.transformations.repository.TransformationRepository;
import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.modules.users.enums.UserRole;
import com.nexo_chain.modules.users.repository.UserRepository;
import com.nexo_chain.shared.security.CurrentUserService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class MetricsServiceImpl implements MetricsService {

    private static final ZoneId HAVANA = ZoneId.of("America/Havana");

    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final LotRepository lotRepository;
    private final BoxRepository boxRepository;
    private final PalletRepository palletRepository;
    private final ShipmentRepository shipmentRepository;
    private final ReceiptRepository receiptRepository;
    private final TransformationRepository transformationRepository;
    private final IncidentRepository incidentRepository;
    private final AuditLogRepository auditLogRepository;
    private final ReminderRepository reminderRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final InventoryBalanceRepository inventoryBalanceRepository;

    public MetricsServiceImpl(
            CurrentUserService currentUserService,
            UserRepository userRepository,
            CompanyRepository companyRepository,
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            LotRepository lotRepository,
            BoxRepository boxRepository,
            PalletRepository palletRepository,
            ShipmentRepository shipmentRepository,
            ReceiptRepository receiptRepository,
            TransformationRepository transformationRepository,
            IncidentRepository incidentRepository,
            AuditLogRepository auditLogRepository,
            ReminderRepository reminderRepository,
            InventoryMovementRepository inventoryMovementRepository,
            InventoryBalanceRepository inventoryBalanceRepository
    ) {
        this.currentUserService = currentUserService;
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.lotRepository = lotRepository;
        this.boxRepository = boxRepository;
        this.palletRepository = palletRepository;
        this.shipmentRepository = shipmentRepository;
        this.receiptRepository = receiptRepository;
        this.transformationRepository = transformationRepository;
        this.incidentRepository = incidentRepository;
        this.auditLogRepository = auditLogRepository;
        this.reminderRepository = reminderRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.inventoryBalanceRepository = inventoryBalanceRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public MetricsOverviewDTO getOverview(UUID requestedCompanyId) {

        UUID companyId = resolveCompanyId(requestedCompanyId);

        LocalDate today = LocalDate.now(HAVANA);
        LocalDateTime sevenDaysAgo = today.minusDays(7).atStartOfDay();

        long totalUsers = countUsers(companyId);
        Map<String, Long> usersByRole = new LinkedHashMap<>();
        long activeUsers = 0;
        long inactiveUsers = 0;

        for (UserRole role : UserRole.values()) {
            long count = countUsersByRole(companyId, role);
            usersByRole.put(role.name(), count);
        }
        activeUsers = countActiveUsers(companyId);
        inactiveUsers = totalUsers - activeUsers;

        long totalCompanies;
        long activeCompanies;
        long inactiveCompanies;

        if (companyId == null) {
            totalCompanies = companyRepository.count();
            activeCompanies = countCompaniesByStatus(null, CompanyStatus.ACTIVE);
            inactiveCompanies = countCompaniesByStatus(null, CompanyStatus.INACTIVE);
        } else {
            CompanyEntity company = companyRepository.findById(companyId).orElse(null);
            totalCompanies = company != null ? 1 : 0;
            activeCompanies = company != null && company.getStatus() == CompanyStatus.ACTIVE ? 1 : 0;
            inactiveCompanies = company != null && company.getStatus() == CompanyStatus.INACTIVE ? 1 : 0;
        }

        long totalProducts = countProducts(companyId);
        long activeProducts = countActiveProducts(companyId);
        long totalCategories = countCategories(companyId);

        long totalLots = countLots(companyId);
        Map<String, Long> lotsByStatus = new LinkedHashMap<>();
        for (LotStatus status : LotStatus.values()) {
            lotsByStatus.put(status.name(), countLotsByStatus(companyId, status));
        }

        long totalBoxes = countBoxes(companyId);
        long totalPallets = countPallets(companyId);

        long totalShipments = countShipments(companyId);
        Map<String, Long> shipmentsByStatus = new LinkedHashMap<>();
        for (ShipmentStatus status : ShipmentStatus.values()) {
            shipmentsByStatus.put(status.name(), countShipmentsByStatus(companyId, status));
        }

        long totalReceipts = countReceipts(companyId);
        long totalTransformations = countTransformations(companyId);

        long totalIncidents = countIncidents(companyId);
        Map<String, Long> incidentsByStatus = new LinkedHashMap<>();
        for (IncidentStatus status : IncidentStatus.values()) {
            incidentsByStatus.put(status.name(), countIncidentsByStatus(companyId, status));
        }
        Map<String, Long> incidentsBySeverity = new LinkedHashMap<>();
        for (IncidentSeverity severity : IncidentSeverity.values()) {
            incidentsBySeverity.put(severity.name(), countIncidentsBySeverity(companyId, severity));
        }

        long totalAuditLogs = countAuditLogs(companyId);

        long totalReminders = countReminders(companyId);
        long pendingReminders = countRemindersByStatus(companyId, ReminderStatus.PENDING);
        long readReminders = countRemindersByStatus(companyId, ReminderStatus.READ);
        long dismissedReminders = countRemindersByStatus(companyId, ReminderStatus.DISMISSED);

        long totalMovements = countInventoryMovements(companyId);
        long totalBalances = countInventoryBalances(companyId);
        BigDecimal totalAvailableBalance = sumInventoryBalances(companyId);

        MetricsOverviewDTO.ActivityMetrics recentActivity = new MetricsOverviewDTO.ActivityMetrics(
                countUsersCreatedAfter(companyId, sevenDaysAgo),
                countCompaniesCreatedAfter(companyId, sevenDaysAgo),
                countProductsCreatedAfter(companyId, sevenDaysAgo),
                countLotsCreatedAfter(companyId, sevenDaysAgo),
                countShipmentsCreatedAfter(companyId, sevenDaysAgo),
                countIncidentsCreatedAfter(companyId, sevenDaysAgo),
                countAuditLogsCreatedAfter(companyId, sevenDaysAgo)
        );

        return new MetricsOverviewDTO(
                today,
                companyId == null ? "PLATFORM" : "COMPANY",
                companyId,
                new MetricsOverviewDTO.UserMetrics(totalUsers, usersByRole, activeUsers, inactiveUsers),
                new MetricsOverviewDTO.CompanyMetrics(totalCompanies, activeCompanies, inactiveCompanies),
                new MetricsOverviewDTO.CatalogMetrics(totalProducts, activeProducts, totalCategories),
                new MetricsOverviewDTO.LotMetrics(totalLots, lotsByStatus),
                new MetricsOverviewDTO.PackagingMetrics(totalBoxes, totalPallets),
                new MetricsOverviewDTO.ShipmentMetrics(totalShipments, shipmentsByStatus),
                new MetricsOverviewDTO.ReceiptMetrics(totalReceipts),
                new MetricsOverviewDTO.TransformationMetrics(totalTransformations),
                new MetricsOverviewDTO.IncidentMetrics(totalIncidents, incidentsByStatus, incidentsBySeverity),
                new MetricsOverviewDTO.AuditMetrics(totalAuditLogs),
                new MetricsOverviewDTO.ReminderMetrics(totalReminders, pendingReminders, readReminders, dismissedReminders),
                new MetricsOverviewDTO.InventoryMetrics(totalMovements, totalAvailableBalance, totalBalances),
                recentActivity
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<MetricsTrendPointDTO> getTrends(int days, UUID requestedCompanyId) {

        if (days < 1) {
            days = 7;
        }
        if (days > 90) {
            days = 90;
        }

        UUID companyId = resolveCompanyId(requestedCompanyId);
        LocalDate startDate = LocalDate.now(HAVANA).minusDays(days - 1);
        LocalDateTime start = startDate.atStartOfDay();

        // Fetch all and filter in memory.
        List<UserEntity> allUsers = userRepository.findAll();
        List<CompanyEntity> allCompanies = companyRepository.findAll();
        List<ProductEntity> allProducts = productRepository.findAll();
        List<LotEntity> allLots = lotRepository.findAll();
        List<ShipmentEntity> allShipments = shipmentRepository.findAll();
        List<IncidentEntity> allIncidents = incidentRepository.findAll();
        List<AuditLogEntity> allAuditLogs = auditLogRepository.findAll();

        Map<LocalDate, long[]> buckets = new LinkedHashMap<>();
        for (int i = 0; i < days; i++) {
            buckets.put(startDate.plusDays(i), new long[7]);
        }

        for (UserEntity entity : allUsers) {
            if (entity.getCreatedAt() == null || entity.getCreatedAt().isBefore(start)) continue;
            if (companyId != null && (entity.getCompany() == null || !companyId.equals(entity.getCompany().getId()))) continue;
            LocalDate date = entity.getCreatedAt().toLocalDate();
            long[] bucket = buckets.get(date);
            if (bucket != null) bucket[0]++;
        }
        for (CompanyEntity entity : allCompanies) {
            if (entity.getCreatedAt() == null || entity.getCreatedAt().isBefore(start)) continue;
            if (companyId != null && !companyId.equals(entity.getId())) continue;
            LocalDate date = entity.getCreatedAt().toLocalDate();
            long[] bucket = buckets.get(date);
            if (bucket != null) bucket[1]++;
        }
        for (ProductEntity entity : allProducts) {
            if (entity.getCreatedAt() == null || entity.getCreatedAt().isBefore(start)) continue;
            if (companyId != null && (entity.getCompany() == null || !companyId.equals(entity.getCompany().getId()))) continue;
            LocalDate date = entity.getCreatedAt().toLocalDate();
            long[] bucket = buckets.get(date);
            if (bucket != null) bucket[2]++;
        }
        for (LotEntity entity : allLots) {
            if (entity.getCreatedAt() == null || entity.getCreatedAt().isBefore(start)) continue;
            if (companyId != null && (entity.getOriginCompany() == null || !companyId.equals(entity.getOriginCompany().getId()))) continue;
            LocalDate date = entity.getCreatedAt().toLocalDate();
            long[] bucket = buckets.get(date);
            if (bucket != null) bucket[3]++;
        }
        for (ShipmentEntity entity : allShipments) {
            if (entity.getCreatedAt() == null || entity.getCreatedAt().isBefore(start)) continue;
            if (companyId != null) {
                boolean related = (entity.getOriginCompany() != null && companyId.equals(entity.getOriginCompany().getId()))
                        || (entity.getDestinationCompany() != null && companyId.equals(entity.getDestinationCompany().getId()));
                if (!related) continue;
            }
            LocalDate date = entity.getCreatedAt().toLocalDate();
            long[] bucket = buckets.get(date);
            if (bucket != null) bucket[4]++;
        }
        for (IncidentEntity entity : allIncidents) {
            if (entity.getCreatedAt() == null || entity.getCreatedAt().isBefore(start)) continue;
            if (companyId != null && (entity.getCompany() == null || !companyId.equals(entity.getCompany().getId()))) continue;
            LocalDate date = entity.getCreatedAt().toLocalDate();
            long[] bucket = buckets.get(date);
            if (bucket != null) bucket[5]++;
        }
        for (AuditLogEntity entity : allAuditLogs) {
            if (entity.getCreatedAt() == null || entity.getCreatedAt().isBefore(start)) continue;
            if (companyId != null && (entity.getCompany() == null || !companyId.equals(entity.getCompany().getId()))) continue;
            LocalDate date = entity.getCreatedAt().toLocalDate();
            long[] bucket = buckets.get(date);
            if (bucket != null) bucket[6]++;
        }

        List<MetricsTrendPointDTO> points = new ArrayList<>();
        for (Map.Entry<LocalDate, long[]> entry : buckets.entrySet()) {
            long[] b = entry.getValue();
            points.add(new MetricsTrendPointDTO(
                    entry.getKey(),
                    b[0], b[1], b[2], b[3], b[4], b[5], b[6]
            ));
        }
        return points;
    }

    private UUID resolveCompanyId(UUID requestedCompanyId) {
        if (currentUserService.isSuperAdmin()) {
            return requestedCompanyId;
        }
        return currentUserService.requireCurrentCompanyId();
    }

    // Count helpers

    private long countUsers(UUID companyId) {
        return userRepository.count(companyFilter(UserEntity.class, companyId, "company"));
    }

    private long countUsersByRole(UUID companyId, UserRole role) {
        Specification<UserEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (companyId != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyId));
            }
            predicates.add(cb.equal(root.get("role"), role));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return userRepository.count(spec);
    }

    private long countActiveUsers(UUID companyId) {
        Specification<UserEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (companyId != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyId));
            }
            predicates.add(cb.isTrue(root.get("active")));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return userRepository.count(spec);
    }

    private long countCompaniesByStatus(UUID companyId, CompanyStatus status) {
        Specification<CompanyEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (companyId != null) {
                predicates.add(cb.equal(root.get("id"), companyId));
            }
            predicates.add(cb.equal(root.get("status"), status));
            if (predicates.isEmpty()) return cb.conjunction();
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return companyRepository.count(spec);
    }

    private long countProducts(UUID companyId) {
        return productRepository.count(companyFilter(ProductEntity.class, companyId, "company"));
    }

    private long countActiveProducts(UUID companyId) {
        Specification<ProductEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (companyId != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyId));
            }
            predicates.add(cb.isTrue(root.get("active")));
            return predicates.isEmpty() ? cb.conjunction() : cb.and(predicates.toArray(new Predicate[0]));
        };
        return productRepository.count(spec);
    }

    private long countCategories(UUID companyId) {
        return categoryRepository.count(companyFilter(CategoryEntity.class, companyId, "company"));
    }

    private long countLots(UUID companyId) {
        return lotRepository.count(companyFilter(LotEntity.class, companyId, "originCompany"));
    }

    private long countLotsByStatus(UUID companyId, LotStatus status) {
        Specification<LotEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (companyId != null) {
                predicates.add(cb.equal(root.get("originCompany").get("id"), companyId));
            }
            predicates.add(cb.equal(root.get("status"), status));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return lotRepository.count(spec);
    }

    private long countBoxes(UUID companyId) {
        return boxRepository.count(companyFilter(BoxEntity.class, companyId, "company"));
    }

    private long countPallets(UUID companyId) {
        return palletRepository.count(companyFilter(PalletEntity.class, companyId, "company"));
    }

    private long countShipments(UUID companyId) {
        if (companyId == null) {
            return shipmentRepository.count();
        }
        Specification<ShipmentEntity> spec = (root, query, cb) -> cb.or(
                cb.equal(root.get("originCompany").get("id"), companyId),
                cb.equal(root.get("destinationCompany").get("id"), companyId)
        );
        return shipmentRepository.count(spec);
    }

    private long countShipmentsByStatus(UUID companyId, ShipmentStatus status) {
        Specification<ShipmentEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), status));
            if (companyId != null) {
                predicates.add(cb.or(
                        cb.equal(root.get("originCompany").get("id"), companyId),
                        cb.equal(root.get("destinationCompany").get("id"), companyId)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return shipmentRepository.count(spec);
    }

    private long countReceipts(UUID companyId) {
        if (companyId == null) {
            return receiptRepository.count();
        }
        Specification<ReceiptEntity> spec = (root, query, cb) -> cb.or(
                cb.equal(root.get("shipment").get("originCompany").get("id"), companyId),
                cb.equal(root.get("shipment").get("destinationCompany").get("id"), companyId)
        );
        return receiptRepository.count(spec);
    }

    private long countTransformations(UUID companyId) {
        if (companyId == null) {
            return transformationRepository.count();
        }
        Specification<TransformationEntity> spec = (root, query, cb) ->
                cb.equal(root.get("company").get("id"), companyId);
        return transformationRepository.count(spec);
    }

    private long countIncidents(UUID companyId) {
        if (companyId == null) {
            return incidentRepository.count();
        }
        Specification<IncidentEntity> spec = (root, query, cb) ->
                cb.equal(root.get("company").get("id"), companyId);
        return incidentRepository.count(spec);
    }

    private long countIncidentsByStatus(UUID companyId, IncidentStatus status) {
        Specification<IncidentEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), status));
            if (companyId != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return incidentRepository.count(spec);
    }

    private long countIncidentsBySeverity(UUID companyId, IncidentSeverity severity) {
        Specification<IncidentEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("severity"), severity));
            if (companyId != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return incidentRepository.count(spec);
    }

    private long countAuditLogs(UUID companyId) {
        if (companyId == null) {
            return auditLogRepository.count();
        }
        Specification<AuditLogEntity> spec = (root, query, cb) ->
                cb.equal(root.get("company").get("id"), companyId);
        return auditLogRepository.count(spec);
    }

    private long countReminders(UUID companyId) {
        if (companyId == null) {
            return reminderRepository.count();
        }
        Specification<ReminderEntity> spec = (root, query, cb) ->
                cb.equal(root.get("company").get("id"), companyId);
        return reminderRepository.count(spec);
    }

    private long countRemindersByStatus(UUID companyId, ReminderStatus status) {
        Specification<ReminderEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), status));
            if (companyId != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return reminderRepository.count(spec);
    }

    private long countInventoryMovements(UUID companyId) {
        if (companyId == null) {
            return inventoryMovementRepository.count();
        }
        Specification<InventoryMovementEntity> spec = (root, query, cb) ->
                cb.equal(root.get("company").get("id"), companyId);
        return inventoryMovementRepository.count(spec);
    }

    private long countInventoryBalances(UUID companyId) {
        if (companyId == null) {
            return inventoryBalanceRepository.count();
        }
        Specification<InventoryBalanceEntity> spec = (root, query, cb) ->
                cb.equal(root.get("company").get("id"), companyId);
        return inventoryBalanceRepository.count(spec);
    }

    private BigDecimal sumInventoryBalances(UUID companyId) {
        return inventoryBalanceRepository.sumQuantityAvailable(companyId);
    }

    private long countUsersCreatedAfter(UUID companyId, LocalDateTime after) {
        Specification<UserEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), after));
            if (companyId != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return userRepository.count(spec);
    }

    private long countCompaniesCreatedAfter(UUID companyId, LocalDateTime after) {
        if (companyId != null) {
            CompanyEntity company = companyRepository.findById(companyId).orElse(null);
            if (company == null || company.getCreatedAt() == null || company.getCreatedAt().isBefore(after)) {
                return 0;
            }
            return 1;
        }
        Specification<CompanyEntity> spec = (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("createdAt"), after);
        return companyRepository.count(spec);
    }

    private long countProductsCreatedAfter(UUID companyId, LocalDateTime after) {
        Specification<ProductEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), after));
            if (companyId != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return productRepository.count(spec);
    }

    private long countLotsCreatedAfter(UUID companyId, LocalDateTime after) {
        Specification<LotEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), after));
            if (companyId != null) {
                predicates.add(cb.equal(root.get("originCompany").get("id"), companyId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return lotRepository.count(spec);
    }

    private long countShipmentsCreatedAfter(UUID companyId, LocalDateTime after) {
        Specification<ShipmentEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), after));
            if (companyId != null) {
                predicates.add(cb.or(
                        cb.equal(root.get("originCompany").get("id"), companyId),
                        cb.equal(root.get("destinationCompany").get("id"), companyId)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return shipmentRepository.count(spec);
    }

    private long countIncidentsCreatedAfter(UUID companyId, LocalDateTime after) {
        Specification<IncidentEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), after));
            if (companyId != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return incidentRepository.count(spec);
    }

    private long countAuditLogsCreatedAfter(UUID companyId, LocalDateTime after) {
        Specification<AuditLogEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), after));
            if (companyId != null) {
                predicates.add(cb.equal(root.get("company").get("id"), companyId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return auditLogRepository.count(spec);
    }

    @SuppressWarnings("unchecked")
    private <T> Specification<T> companyFilter(Class<T> entityClass, UUID companyId, String companyField) {
        return (root, query, cb) -> {
            if (companyId == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get(companyField).get("id"), companyId);
        };
    }
}
