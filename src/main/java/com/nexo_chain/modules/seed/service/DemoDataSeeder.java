package com.nexo_chain.modules.seed.service;

import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.modules.box_lots.entity.BoxLotEntity;
import com.nexo_chain.modules.box_lots.entity.BoxLotId;
import com.nexo_chain.modules.box_lots.repository.BoxLotRepository;
import com.nexo_chain.modules.boxes.entity.BoxEntity;
import com.nexo_chain.modules.boxes.repository.BoxRepository;
import com.nexo_chain.modules.categories.entity.CategoryEntity;
import com.nexo_chain.modules.categories.repository.CategoryRepository;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.incidents.entity.IncidentEntity;
import com.nexo_chain.modules.incidents.enums.IncidentSeverity;
import com.nexo_chain.modules.incidents.enums.IncidentStatus;
import com.nexo_chain.modules.incidents.enums.IncidentType;
import com.nexo_chain.modules.incidents.repository.IncidentRepository;
import com.nexo_chain.modules.inventory.service.InventoryService;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.enums.LotQuality;
import com.nexo_chain.modules.lots.enums.LotStatus;
import com.nexo_chain.modules.lots.lot_status_changes.entity.LotStatusChangeEntity;
import com.nexo_chain.modules.lots.lot_status_changes.repository.LotStatusChangeRepository;
import com.nexo_chain.modules.lots.repository.LotRepository;
import com.nexo_chain.modules.pallet_boxes.entity.PalletBoxEntity;
import com.nexo_chain.modules.pallet_boxes.repository.PalletBoxRepository;
import com.nexo_chain.modules.pallets.entity.PalletEntity;
import com.nexo_chain.modules.pallets.repository.PalletRepository;
import com.nexo_chain.modules.product_components.entity.ProductComponentEntity;
import com.nexo_chain.modules.product_components.repository.ProductComponentRepository;
import com.nexo_chain.modules.products.entity.ProductEntity;
import com.nexo_chain.modules.products.repository.ProductRepository;
import com.nexo_chain.modules.receipt_items.entity.ReceiptItemEntity;
import com.nexo_chain.modules.receipt_items.repository.ReceiptItemRepository;
import com.nexo_chain.modules.receipts.entity.ReceiptEntity;
import com.nexo_chain.modules.receipts.repository.ReceiptRepository;
import com.nexo_chain.modules.reminders.entity.ReminderEntity;
import com.nexo_chain.modules.reminders.enums.ReminderPriority;
import com.nexo_chain.modules.reminders.enums.ReminderStatus;
import com.nexo_chain.modules.reminders.enums.ReminderType;
import com.nexo_chain.modules.reminders.repository.ReminderRepository;
import com.nexo_chain.modules.seed.catalog.DemoSeedCatalog;
import com.nexo_chain.modules.seed.catalog.DemoSeedCatalog.BoxSeed;
import com.nexo_chain.modules.seed.catalog.DemoSeedCatalog.CategorySeed;
import com.nexo_chain.modules.seed.catalog.DemoSeedCatalog.CompanySeed;
import com.nexo_chain.modules.seed.catalog.DemoSeedCatalog.ComponentSeed;
import com.nexo_chain.modules.seed.catalog.DemoSeedCatalog.LotSeed;
import com.nexo_chain.modules.seed.catalog.DemoSeedCatalog.PalletSeed;
import com.nexo_chain.modules.seed.catalog.DemoSeedCatalog.ProductSeed;
import com.nexo_chain.modules.seed.catalog.DemoSeedCatalog.ShipmentItemSeed;
import com.nexo_chain.modules.seed.catalog.DemoSeedCatalog.ShipmentSeed;
import com.nexo_chain.modules.seed.catalog.DemoSeedCatalog.UserSeed;
import com.nexo_chain.modules.seed.dto.SeedResultDTO;
import com.nexo_chain.modules.shipment_items.entity.ShipmentItemEntity;
import com.nexo_chain.modules.shipment_items.repository.ShipmentItemRepository;
import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import com.nexo_chain.modules.shipments.enums.ShipmentStatus;
import com.nexo_chain.modules.shipments.repository.ShipmentRepository;
import com.nexo_chain.modules.transformation_inputs.entity.TransformationInputEntity;
import com.nexo_chain.modules.transformation_inputs.repository.TransformationInputRepository;
import com.nexo_chain.modules.transformation_outputs.entity.TransformationOutputEntity;
import com.nexo_chain.modules.transformation_outputs.repository.TransformationOutputRepository;
import com.nexo_chain.modules.transformations.entity.TransformationEntity;
import com.nexo_chain.modules.transformations.enums.TransformationStatus;
import com.nexo_chain.modules.transformations.enums.TransformationType;
import com.nexo_chain.modules.transformations.repository.TransformationRepository;
import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.modules.users.enums.UserRole;
import com.nexo_chain.modules.users.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DemoDataSeeder {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ProductComponentRepository productComponentRepository;
    private final LotRepository lotRepository;
    private final BoxRepository boxRepository;
    private final BoxLotRepository boxLotRepository;
    private final PalletRepository palletRepository;
    private final PalletBoxRepository palletBoxRepository;
    private final ShipmentRepository shipmentRepository;
    private final ShipmentItemRepository shipmentItemRepository;
    private final ReceiptRepository receiptRepository;
    private final ReceiptItemRepository receiptItemRepository;
    private final IncidentRepository incidentRepository;
    private final TransformationRepository transformationRepository;
    private final TransformationInputRepository transformationInputRepository;
    private final TransformationOutputRepository transformationOutputRepository;
    private final ReminderRepository reminderRepository;
    private final LotStatusChangeRepository lotStatusChangeRepository;
    private final InventoryService inventoryService;
    private final AuditLogService auditLogService;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;
    private final EntityManager entityManager;

    public DemoDataSeeder(
            CompanyRepository companyRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            ProductComponentRepository productComponentRepository,
            LotRepository lotRepository,
            BoxRepository boxRepository,
            BoxLotRepository boxLotRepository,
            PalletRepository palletRepository,
            PalletBoxRepository palletBoxRepository,
            ShipmentRepository shipmentRepository,
            ShipmentItemRepository shipmentItemRepository,
            ReceiptRepository receiptRepository,
            ReceiptItemRepository receiptItemRepository,
            IncidentRepository incidentRepository,
            TransformationRepository transformationRepository,
            TransformationInputRepository transformationInputRepository,
            TransformationOutputRepository transformationOutputRepository,
            ReminderRepository reminderRepository,
            LotStatusChangeRepository lotStatusChangeRepository,
            InventoryService inventoryService,
            AuditLogService auditLogService,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate,
            EntityManager entityManager
    ) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.productComponentRepository = productComponentRepository;
        this.lotRepository = lotRepository;
        this.boxRepository = boxRepository;
        this.boxLotRepository = boxLotRepository;
        this.palletRepository = palletRepository;
        this.palletBoxRepository = palletBoxRepository;
        this.shipmentRepository = shipmentRepository;
        this.shipmentItemRepository = shipmentItemRepository;
        this.receiptRepository = receiptRepository;
        this.receiptItemRepository = receiptItemRepository;
        this.incidentRepository = incidentRepository;
        this.transformationRepository = transformationRepository;
        this.transformationInputRepository = transformationInputRepository;
        this.transformationOutputRepository = transformationOutputRepository;
        this.reminderRepository = reminderRepository;
        this.lotStatusChangeRepository = lotStatusChangeRepository;
        this.inventoryService = inventoryService;
        this.auditLogService = auditLogService;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
        this.entityManager = entityManager;
    }

    @Transactional
    public SeedResultDTO seedDemoData(String superAdminEmail, boolean cleared) {
        Map<String, CompanyEntity> companies = seedCompanies();
        Map<String, UserEntity> users = seedUsers(companies);
        Map<String, CategoryEntity> categories = seedCategories(companies);
        Map<String, ProductEntity> products = seedProducts(companies, categories);
        seedComponents(products);
        Map<String, LotEntity> lots = seedLots(companies, products, users);
        Map<String, BoxEntity> boxes = seedBoxes(companies, lots);
        Map<String, PalletEntity> pallets = seedPallets(companies, boxes);
        Map<String, ShipmentEntity> shipments = seedShipments(companies, users, lots);
        Map<String, ShipmentItemEntity> shipmentItems = shipmentItemsByShipmentAndLot(shipments);
        Map<String, ReceiptEntity> receipts = seedReceipts(shipments, shipmentItems, users);
        seedIncidents(companies, users, lots, shipments, receipts);
        Map<String, LotEntity> transformationLots = seedTransformations(companies, users, products, lots);
        seedLotStatusChanges(lots, users);
        seedReminders(companies, users, lots, shipments);
        seedAuditLogs(companies, users, lots, products, shipments, receipts);

        applyRelativeTimestamps();

        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("companies", companies.size());
        counts.put("users", users.size());
        counts.put("categories", categories.size());
        counts.put("products", products.size());
        counts.put("lots", lots.size() + transformationLots.size());
        counts.put("boxes", boxes.size());
        counts.put("pallets", pallets.size());
        counts.put("shipments", shipments.size());
        counts.put("receipts", receipts.size());
        counts.put("transformationLots", transformationLots.size());

        return new SeedResultDTO(
                "DEMO",
                cleared,
                superAdminEmail,
                counts,
                LocalDateTime.now()
        );
    }

    private Map<String, CompanyEntity> seedCompanies() {
        Map<String, CompanyEntity> result = new LinkedHashMap<>();

        for (CompanySeed seed : DemoSeedCatalog.COMPANIES) {
            CompanyEntity company = new CompanyEntity();
            company.setName(seed.name());
            company.setTaxIdentifier(seed.taxIdentifier());
            company.setEmail(seed.email());
            company.setPhone(seed.phone());
            company.setAddress(seed.address());
            company.setStatus(seed.status());
            result.put(seed.key(), companyRepository.saveAndFlush(company));
        }

        return result;
    }

    private Map<String, UserEntity> seedUsers(Map<String, CompanyEntity> companies) {
        Map<String, UserEntity> result = new LinkedHashMap<>();
        String passwordHash = passwordEncoder.encode(DemoSeedCatalog.DEMO_PASSWORD);

        for (UserSeed seed : DemoSeedCatalog.USERS) {
            UserEntity user = new UserEntity();
            user.setCompany(companies.get(seed.companyKey()));
            user.setFullName(seed.fullName());
            user.setEmail(seed.email());
            user.setPasswordHash(passwordHash);
            user.setRole(seed.role());
            user.setActive(seed.active());
            result.put(userKey(seed.companyKey(), seed.role()), userRepository.saveAndFlush(user));
        }

        return result;
    }

    private Map<String, CategoryEntity> seedCategories(Map<String, CompanyEntity> companies) {
        Map<String, CategoryEntity> result = new LinkedHashMap<>();

        for (CategorySeed seed : DemoSeedCatalog.CATEGORIES) {
            CategoryEntity category = new CategoryEntity();
            category.setCompany(companies.get(seed.companyKey()));
            category.setName(seed.name());
            category.setDescription(seed.description());
            category.setActive(seed.active());
            result.put(categoryKey(seed.companyKey(), seed.name()), categoryRepository.saveAndFlush(category));
        }

        return result;
    }

    private Map<String, ProductEntity> seedProducts(
            Map<String, CompanyEntity> companies,
            Map<String, CategoryEntity> categories
    ) {
        Map<String, ProductEntity> result = new LinkedHashMap<>();

        for (ProductSeed seed : DemoSeedCatalog.PRODUCTS) {
            ProductEntity product = new ProductEntity();
            product.setCompany(companies.get(seed.companyKey()));
            product.setCategory(categories.get(categoryKey(seed.companyKey(), seed.categoryName())));
            product.setSku(seed.sku());
            product.setName(seed.name());
            product.setDescription(seed.description());
            product.setUnitOfMeasure(seed.unitOfMeasure());
            product.setActive(seed.active());
            result.put(productKey(seed.companyKey(), seed.sku()), productRepository.saveAndFlush(product));
        }

        return result;
    }

    private void seedComponents(Map<String, ProductEntity> products) {
        for (ComponentSeed seed : DemoSeedCatalog.COMPONENTS) {
            ProductComponentEntity component = new ProductComponentEntity();
            component.setProduct(products.get(productKey(seed.companyKey(), seed.productSku())));
            component.setComponentProduct(products.get(productKey(seed.companyKey(), seed.componentSku())));
            component.setQuantity(seed.quantity());
            productComponentRepository.save(component);
        }
    }

    private Map<String, LotEntity> seedLots(
            Map<String, CompanyEntity> companies,
            Map<String, ProductEntity> products,
            Map<String, UserEntity> users
    ) {
        Map<String, LotEntity> result = new LinkedHashMap<>();

        for (LotSeed seed : DemoSeedCatalog.LOTS) {
            CompanyEntity company = companies.get(seed.companyKey());
            UserEntity creator = defaultUser(users, seed.companyKey());

            LotEntity lot = new LotEntity();
            lot.setProduct(products.get(productKey(seed.companyKey(), seed.productSku())));
            lot.setOriginCompany(company);
            lot.setPreviousCompany(previousCompany(seed.companyKey(), companies));
            lot.setLotCode(seed.lotCode());
            lot.setQrToken(UUID.randomUUID());
            lot.setStatus(seed.status());
            lot.setQuality(seed.quality());
            lot.setInitialQuantity(seed.initialQuantity());
            lot.setManufactureDate(LocalDate.now().minusDays(seed.manufactureDaysAgo()));
            lot.setExpirationDate(LocalDate.now().plusDays(seed.expirationDaysFromNow()));
            lot.setCreatedBy(creator);

            LotEntity saved = lotRepository.saveAndFlush(lot);
            result.put(seed.lotCode(), saved);

            if (seed.initialQuantity().signum() > 0) {
                inventoryService.registerLotCreated(saved, creator.getId());
            }
        }

        return result;
    }

    private Map<String, BoxEntity> seedBoxes(
            Map<String, CompanyEntity> companies,
            Map<String, LotEntity> lots
    ) {
        Map<String, BoxEntity> result = new LinkedHashMap<>();

        for (BoxSeed seed : DemoSeedCatalog.BOXES) {
            BoxEntity box = new BoxEntity();
            box.setCompany(companies.get(seed.companyKey()));
            box.setBoxCode(seed.boxCode());
            box.setStatus(seed.status());
            box.setQrToken(UUID.randomUUID());
            BoxEntity savedBox = boxRepository.saveAndFlush(box);
            result.put(seed.boxCode(), savedBox);

            for (String lotCode : seed.lotCodes()) {
                LotEntity lot = lots.get(lotCode);
                BoxLotId id = new BoxLotId(savedBox.getId(), lot.getId());

                BoxLotEntity boxLot = new BoxLotEntity();
                boxLot.setId(id);
                boxLot.setBox(savedBox);
                boxLot.setLot(lot);
                boxLot.setQuantity(new BigDecimal("10.0000"));
                boxLotRepository.save(boxLot);
            }
        }

        return result;
    }

    private Map<String, PalletEntity> seedPallets(
            Map<String, CompanyEntity> companies,
            Map<String, BoxEntity> boxes
    ) {
        Map<String, PalletEntity> result = new LinkedHashMap<>();

        for (PalletSeed seed : DemoSeedCatalog.PALLETS) {
            PalletEntity pallet = new PalletEntity();
            pallet.setCompany(companies.get(seed.companyKey()));
            pallet.setPalletCode(seed.palletCode());
            pallet.setStatus(seed.status());
            pallet.setQrToken(UUID.randomUUID());
            PalletEntity savedPallet = palletRepository.saveAndFlush(pallet);
            result.put(seed.palletCode(), savedPallet);

            for (String boxCode : seed.boxCodes()) {
                PalletBoxEntity palletBox = new PalletBoxEntity();
                palletBox.setBox(boxes.get(boxCode));
                palletBox.setPallet(savedPallet);
                palletBoxRepository.save(palletBox);
            }
        }

        return result;
    }

    private Map<String, ShipmentEntity> seedShipments(
            Map<String, CompanyEntity> companies,
            Map<String, UserEntity> users,
            Map<String, LotEntity> lots
    ) {
        Map<String, ShipmentEntity> result = new LinkedHashMap<>();

        for (ShipmentSeed seed : DemoSeedCatalog.SHIPMENTS) {
            CompanyEntity origin = companies.get(seed.originCompanyKey());
            CompanyEntity destination = companies.get(seed.destinationCompanyKey());
            UserEntity creator = defaultUser(users, seed.originCompanyKey());
            ShipmentStatus status = ShipmentStatus.valueOf(seed.status());

            ShipmentEntity shipment = new ShipmentEntity();
            shipment.setShipmentCode(seed.shipmentCode());
            shipment.setOriginCompany(origin);
            shipment.setDestinationCompany(destination);
            shipment.setPreviousCompany(seed.previousCompanyKey() != null
                    ? companies.get(seed.previousCompanyKey()) : null);
            shipment.setCreatedBy(creator);
            shipment.setStatus(status);
            shipment.setNotes(seed.notes());

            if (isDispatched(status)) {
                shipment.setDispatchedBy(creator);
                shipment.setDispatchedAt(LocalDateTime.now().minusDays(Math.max(0, seed.createdDaysAgo() - 1)));
            }

            ShipmentEntity saved = shipmentRepository.saveAndFlush(shipment);
            result.put(seed.shipmentCode(), saved);

            for (ShipmentItemSeed itemSeed : seed.items()) {
                LotEntity lot = lots.get(itemSeed.lotCode());

                ShipmentItemEntity item = new ShipmentItemEntity();
                item.setShipment(saved);
                item.setLot(lot);
                item.setQuantityDispatched(itemSeed.quantityDispatched());
                shipmentItemRepository.saveAndFlush(item);

                if (isDispatched(status)) {
                    inventoryService.registerDispatchOut(
                            origin,
                            lot,
                            itemSeed.quantityDispatched(),
                            saved.getId(),
                            "Dispatch of shipment " + saved.getShipmentCode(),
                            creator.getId()
                    );
                }
            }
        }

        return result;
    }

    private Map<String, ShipmentItemEntity> shipmentItemsByShipmentAndLot(
            Map<String, ShipmentEntity> shipments
    ) {
        Map<String, ShipmentItemEntity> result = new LinkedHashMap<>();

        for (ShipmentEntity shipment : shipments.values()) {
            for (ShipmentItemEntity item : shipmentItemRepository.findAllByShipmentId(shipment.getId())) {
                result.put(shipment.getShipmentCode() + "|" + item.getLot().getLotCode(), item);
            }
        }

        return result;
    }

    private Map<String, ReceiptEntity> seedReceipts(
            Map<String, ShipmentEntity> shipments,
            Map<String, ShipmentItemEntity> shipmentItems,
            Map<String, UserEntity> users
    ) {
        Map<String, ReceiptEntity> result = new LinkedHashMap<>();

        result.put("REC-EMP-AGRO-001", createReceipt(
                "REC-EMP-AGRO-001",
                shipments.get("SHIP-EMP-AGRO-001"),
                defaultUser(users, DemoSeedCatalog.AGRO),
                false,
                LocalDateTime.now().minusDays(2),
                "Recepción parcial, queda pendiente una segunda entrega",
                Map.of(
                        "EMP-CAJ-001", new BigDecimal("250.0000"),
                        "EMP-BOL-001", new BigDecimal("280.0000")
                ),
                shipmentItems
        ));

        result.put("REC-AGRO-LOG-001", createReceipt(
                "REC-AGRO-LOG-001",
                shipments.get("SHIP-AGRO-LOG-001"),
                defaultUser(users, DemoSeedCatalog.LOGISTICA),
                true,
                LocalDateTime.now().minusDays(4),
                "Recepción completa conforme al despacho",
                Map.of(
                        "AGRO-PLA-001", new BigDecimal("60.0000"),
                        "AGRO-CAF-001", new BigDecimal("20.0000")
                ),
                shipmentItems
        ));

        result.put("REC-CARIBE-EMP-001", createReceipt(
                "REC-CARIBE-EMP-001",
                shipments.get("SHIP-CARIBE-EMP-001"),
                defaultUser(users, DemoSeedCatalog.EMPAQUES),
                true,
                LocalDateTime.now().minusDays(1),
                "Recepción final con faltantes reportados",
                Map.of(
                        "CARIBE-PAP-001", new BigDecimal("80.0000"),
                        "CARIBE-MAN-001", new BigDecimal("45.0000")
                ),
                shipmentItems
        ));

        return result;
    }

    private ReceiptEntity createReceipt(
            String receiptCode,
            ShipmentEntity shipment,
            UserEntity receiver,
            boolean finalReceipt,
            LocalDateTime receivedAt,
            String notes,
            Map<String, BigDecimal> receivedByLot,
            Map<String, ShipmentItemEntity> shipmentItems
    ) {
        ReceiptEntity receipt = new ReceiptEntity();
        receipt.setReceiptCode(receiptCode);
        receipt.setShipment(shipment);
        receipt.setReceivedBy(receiver);
        receipt.setFinalReceipt(finalReceipt);
        receipt.setNotes(notes);
        receipt.setReceivedAt(receivedAt);
        ReceiptEntity saved = receiptRepository.saveAndFlush(receipt);

        boolean shortfall = false;

        for (Map.Entry<String, BigDecimal> entry : receivedByLot.entrySet()) {
            ShipmentItemEntity item = shipmentItems.get(shipment.getShipmentCode() + "|" + entry.getKey());

            ReceiptItemEntity receiptItem = new ReceiptItemEntity();
            receiptItem.setReceipt(saved);
            receiptItem.setShipment(shipment);
            receiptItem.setShipmentItem(item);
            receiptItem.setQuantityReceived(entry.getValue());
            receiptItem.setNotes("Cantidad verificada en destino");
            receiptItemRepository.save(receiptItem);

            if (entry.getValue().signum() > 0) {
                inventoryService.registerReceiptIn(
                        shipment.getDestinationCompany(),
                        item.getLot(),
                        entry.getValue(),
                        saved.getId(),
                        "Receipt " + saved.getReceiptCode(),
                        receiver.getId()
                );
            }

            if (entry.getValue().compareTo(item.getQuantityDispatched()) < 0) {
                shortfall = true;
            }
        }

        receiptItemRepository.flush();

        if (finalReceipt) {
            shipment.setStatus(shortfall ? ShipmentStatus.DISCREPANCY : ShipmentStatus.RECEIVED);
        } else {
            shipment.setStatus(ShipmentStatus.PARTIALLY_RECEIVED);
        }
        shipmentRepository.saveAndFlush(shipment);

        return saved;
    }

    private void seedIncidents(
            Map<String, CompanyEntity> companies,
            Map<String, UserEntity> users,
            Map<String, LotEntity> lots,
            Map<String, ShipmentEntity> shipments,
            Map<String, ReceiptEntity> receipts
    ) {
        createIncident(
                "INC-DEMO-001", companies.get(DemoSeedCatalog.EMPAQUES), null,
                shipments.get("SHIP-CARIBE-EMP-001"), receipts.get("REC-CARIBE-EMP-001"),
                defaultUser(users, DemoSeedCatalog.EMPAQUES), true,
                IncidentType.QUANTITY_DISCREPANCY, IncidentSeverity.HIGH,
                "La recepción final presenta un faltante de 20 kg de papaya y 5 kg de mango.",
                IncidentStatus.OPEN, null, null, null
        );

        createIncident(
                "INC-DEMO-002", companies.get(DemoSeedCatalog.AGRO), lots.get("AGRO-MAN-002"),
                null, null, defaultUser(users, DemoSeedCatalog.AGRO), false,
                IncidentType.LOT_BLOCKED, IncidentSeverity.CRITICAL,
                "Lote bloqueado preventivamente por resultado de laboratorio pendiente.",
                IncidentStatus.IN_PROGRESS, null, null, null
        );

        createIncident(
                "INC-DEMO-003", companies.get(DemoSeedCatalog.CARIBE), lots.get("CARIBE-NAR-001"),
                null, null, defaultUser(users, DemoSeedCatalog.CARIBE), false,
                IncidentType.RECALL, IncidentSeverity.CRITICAL,
                "Retiro preventivo de naranja Valencia por reclamo de calidad.",
                IncidentStatus.RESOLVED,
                "Lote retirado del inventario y destruido según protocolo.",
                defaultUser(users, DemoSeedCatalog.CARIBE),
                LocalDateTime.now().minusDays(3)
        );

        createIncident(
                "INC-DEMO-004", companies.get(DemoSeedCatalog.LOGISTICA), null,
                null, null, defaultUser(users, DemoSeedCatalog.LOGISTICA), false,
                IncidentType.OTHER, IncidentSeverity.LOW,
                "Demora en la revisión física del inventario del turno nocturno.",
                IncidentStatus.OPEN, null, null, null
        );

        createIncident(
                "INC-DEMO-005", companies.get(DemoSeedCatalog.EMPAQUES), lots.get("EMP-CAJ-001"),
                null, null, defaultUser(users, DemoSeedCatalog.EMPAQUES), false,
                IncidentType.DAMAGED, IncidentSeverity.MEDIUM,
                "Se detectaron cajas aplastadas durante la manipulación interna.",
                IncidentStatus.IN_PROGRESS, null, null, null
        );
    }

    private void createIncident(
            String code,
            CompanyEntity company,
            LotEntity lot,
            ShipmentEntity shipment,
            ReceiptEntity receipt,
            UserEntity reportedBy,
            boolean automatic,
            IncidentType type,
            IncidentSeverity severity,
            String description,
            IncidentStatus status,
            String resolution,
            UserEntity resolvedBy,
            LocalDateTime resolvedAt
    ) {
        IncidentEntity incident = new IncidentEntity();
        incident.setIncidentCode(code);
        incident.setCompany(company);
        incident.setLot(lot);
        incident.setShipment(shipment);
        incident.setReceipt(receipt);
        incident.setReportedBy(reportedBy);
        incident.setAutomatic(automatic);
        incident.setIncidentType(type);
        incident.setSeverity(severity);
        incident.setDescription(description);
        incident.setStatus(status);
        incident.setResolution(resolution);
        incident.setResolvedBy(resolvedBy);
        incident.setResolvedAt(resolvedAt);
        incidentRepository.saveAndFlush(incident);
    }

    private Map<String, LotEntity> seedTransformations(
            Map<String, CompanyEntity> companies,
            Map<String, UserEntity> users,
            Map<String, ProductEntity> products,
            Map<String, LotEntity> lots
    ) {
        Map<String, LotEntity> outputLots = new LinkedHashMap<>();

        TransformationEntity agroTransformation = createTransformation(
                "TR-DEMO-AGRO-001",
                companies.get(DemoSeedCatalog.AGRO),
                defaultUser(users, DemoSeedCatalog.AGRO),
                TransformationType.MANUFACTURE,
                "Producción de pulpa de manzana a partir de manzana fresca.",
                TransformationStatus.COMPLETED,
                LocalDateTime.now().minusDays(5)
        );

        addTransformationInput(
                agroTransformation,
                lots.get("AGRO-MAN-001"),
                new BigDecimal("40.0000"),
                defaultUser(users, DemoSeedCatalog.AGRO)
        );

        LotEntity pulpLot = createTransformationOutputLot(
                "AGRO-PULPA-001",
                companies.get(DemoSeedCatalog.AGRO),
                products.get(productKey(DemoSeedCatalog.AGRO, "PULPA-MANZANA-001")),
                defaultUser(users, DemoSeedCatalog.AGRO),
                new BigDecimal("30.0000"),
                LotQuality.PREMIUM,
                LocalDate.now().minusDays(5),
                LocalDate.now().plusDays(20)
        );
        addTransformationOutput(agroTransformation, pulpLot, new BigDecimal("30.0000"),
                defaultUser(users, DemoSeedCatalog.AGRO));
        outputLots.put(pulpLot.getLotCode(), pulpLot);

        TransformationEntity caribeTransformation = createTransformation(
                "TR-DEMO-CARIBE-001",
                companies.get(DemoSeedCatalog.CARIBE),
                defaultUser(users, DemoSeedCatalog.CARIBE),
                TransformationType.MIX,
                "Mezcla de mango y papaya para la línea de jugos tropicales.",
                TransformationStatus.COMPLETED,
                LocalDateTime.now().minusDays(2)
        );

        addTransformationInput(
                caribeTransformation,
                lots.get("CARIBE-MAN-001"),
                new BigDecimal("30.0000"),
                defaultUser(users, DemoSeedCatalog.CARIBE)
        );
        addTransformationInput(
                caribeTransformation,
                lots.get("CARIBE-PAP-001"),
                new BigDecimal("20.0000"),
                defaultUser(users, DemoSeedCatalog.CARIBE)
        );

        LotEntity juiceLot = createTransformationOutputLot(
                "CARIBE-JUG-002",
                companies.get(DemoSeedCatalog.CARIBE),
                products.get(productKey(DemoSeedCatalog.CARIBE, "JUGO-TROPICAL-001")),
                defaultUser(users, DemoSeedCatalog.CARIBE),
                new BigDecimal("40.0000"),
                LotQuality.STANDARD,
                LocalDate.now().minusDays(2),
                LocalDate.now().plusDays(12)
        );
        addTransformationOutput(caribeTransformation, juiceLot, new BigDecimal("40.0000"),
                defaultUser(users, DemoSeedCatalog.CARIBE));
        outputLots.put(juiceLot.getLotCode(), juiceLot);

        createTransformation(
                "TR-DEMO-LOG-001",
                companies.get(DemoSeedCatalog.LOGISTICA),
                defaultUser(users, DemoSeedCatalog.LOGISTICA),
                TransformationType.REPACK,
                "Reempaque cancelado por cambio de pedido del cliente.",
                TransformationStatus.CANCELLED,
                LocalDateTime.now().minusDays(8)
        );

        return outputLots;
    }

    private TransformationEntity createTransformation(
            String code,
            CompanyEntity company,
            UserEntity performedBy,
            TransformationType type,
            String description,
            TransformationStatus status,
            LocalDateTime performedAt
    ) {
        TransformationEntity transformation = new TransformationEntity();
        transformation.setTransformationCode(code);
        transformation.setCompany(company);
        transformation.setPerformedBy(performedBy);
        transformation.setTransformationType(type);
        transformation.setDescription(description);
        transformation.setStatus(status);
        transformation.setPerformedAt(performedAt);
        return transformationRepository.saveAndFlush(transformation);
    }

    private void addTransformationInput(
            TransformationEntity transformation,
            LotEntity lot,
            BigDecimal quantity,
            UserEntity performer
    ) {
        TransformationInputEntity input = new TransformationInputEntity();
        input.setTransformation(transformation);
        input.setLot(lot);
        input.setQuantityConsumed(quantity);
        transformationInputRepository.saveAndFlush(input);

        inventoryService.registerTransformationConsumption(
                transformation.getCompany(),
                lot,
                quantity,
                transformation.getId(),
                "Transformation " + transformation.getTransformationCode(),
                performer.getId()
        );
    }

    private void addTransformationOutput(
            TransformationEntity transformation,
            LotEntity lot,
            BigDecimal quantity,
            UserEntity performer
    ) {
        TransformationOutputEntity output = new TransformationOutputEntity();
        output.setTransformation(transformation);
        output.setLot(lot);
        output.setQuantityProduced(quantity);
        transformationOutputRepository.saveAndFlush(output);

        inventoryService.registerTransformationOutput(
                transformation.getCompany(),
                lot,
                quantity,
                transformation.getId(),
                "Transformation " + transformation.getTransformationCode(),
                performer.getId()
        );
    }

    private LotEntity createTransformationOutputLot(
            String code,
            CompanyEntity company,
            ProductEntity product,
            UserEntity createdBy,
            BigDecimal quantity,
            LotQuality quality,
            LocalDate manufactureDate,
            LocalDate expirationDate
    ) {
        LotEntity lot = new LotEntity();
        lot.setProduct(product);
        lot.setOriginCompany(company);
        lot.setPreviousCompany(null);
        lot.setLotCode(code);
        lot.setQrToken(UUID.randomUUID());
        lot.setStatus(LotStatus.ACTIVE);
        lot.setQuality(quality);
        lot.setInitialQuantity(quantity);
        lot.setManufactureDate(manufactureDate);
        lot.setExpirationDate(expirationDate);
        lot.setCreatedBy(createdBy);
        return lotRepository.saveAndFlush(lot);
    }

    private void seedLotStatusChanges(Map<String, LotEntity> lots, Map<String, UserEntity> users) {
        createLotStatusChange(
                lots.get("AGRO-MAN-002"),
                LotStatus.ACTIVE,
                LotStatus.BLOCKED,
                "Bloqueo preventivo por resultado de laboratorio pendiente.",
                defaultUser(users, DemoSeedCatalog.AGRO),
                LocalDateTime.now().minusDays(4)
        );

        createLotStatusChange(
                lots.get("CARIBE-NAR-001"),
                LotStatus.ACTIVE,
                LotStatus.RECALLED,
                "Retiro del lote por reclamo de calidad del cliente.",
                defaultUser(users, DemoSeedCatalog.CARIBE),
                LocalDateTime.now().minusDays(6)
        );
    }

    private void createLotStatusChange(
            LotEntity lot,
            LotStatus from,
            LotStatus to,
            String reason,
            UserEntity changedBy,
            LocalDateTime changedAt
    ) {
        LotStatusChangeEntity change = new LotStatusChangeEntity();
        change.setLot(lot);
        change.setFromStatus(from);
        change.setToStatus(to);
        change.setReason(reason);
        change.setChangedBy(changedBy);
        lotStatusChangeRepository.saveAndFlush(change);
        jdbcTemplate.update(
                "UPDATE lot_status_changes SET changed_at = ? WHERE id = ?",
                changedAt,
                change.getId()
        );
    }

    private void seedReminders(
            Map<String, CompanyEntity> companies,
            Map<String, UserEntity> users,
            Map<String, LotEntity> lots,
            Map<String, ShipmentEntity> shipments
    ) {
        int sequence = 0;

        for (String companyKey : List.of(
                DemoSeedCatalog.AGRO,
                DemoSeedCatalog.CARIBE,
                DemoSeedCatalog.LOGISTICA,
                DemoSeedCatalog.EMPAQUES
        )) {
            UserEntity admin = defaultUser(users, companyKey);
            UserEntity manager = user(users, companyKey, UserRole.MANAGER);
            CompanyEntity company = companies.get(companyKey);

            sequence = addReminder(sequence, admin, company, ReminderType.PENDING_RECEIPTS,
                    ReminderPriority.HIGH, ReminderStatus.PENDING,
                    "Recepciones pendientes",
                    "Hay envíos despachados que todavía no tienen recepción final.",
                    "SHIPMENT", shipments.get("SHIP-CARIBE-LOG-001") != null
                            ? shipments.get("SHIP-CARIBE-LOG-001").getId() : null);

            sequence = addReminder(sequence, admin, company, ReminderType.OPEN_INCIDENTS,
                    ReminderPriority.MEDIUM, ReminderStatus.READ,
                    "Incidencias abiertas",
                    "Revise las incidencias abiertas y registre una resolución.",
                    "INCIDENT", null);

            sequence = addReminder(sequence, admin, company, ReminderType.EXPIRING_LOTS,
                    ReminderPriority.HIGH, ReminderStatus.PENDING,
                    "Lotes próximos a vencer",
                    "Existen lotes que vencen en los próximos días.",
                    "LOT", lots.values().stream().findFirst().map(LotEntity::getId).orElse(null));

            sequence = addReminder(sequence, manager, company, ReminderType.BLOCKED_LOTS,
                    ReminderPriority.CRITICAL, ReminderStatus.PENDING,
                    "Lotes bloqueados",
                    "Hay lotes bloqueados que requieren revisión antes de operar.",
                    "LOT", lots.get("AGRO-MAN-002") != null
                            ? lots.get("AGRO-MAN-002").getId() : null);

            sequence = addReminder(sequence, manager, company, ReminderType.STALE_DRAFT_SHIPMENTS,
                    ReminderPriority.MEDIUM, ReminderStatus.DISMISSED,
                    "Borradores antiguos",
                    "Existen envíos en borrador sin movimiento reciente.",
                    "SHIPMENT", shipments.get("SHIP-AGRO-CARIBE-001").getId());
        }

        UserEntity inactiveAdmin = defaultUser(users, DemoSeedCatalog.HORIZONTE);
        addReminder(sequence, inactiveAdmin, companies.get(DemoSeedCatalog.HORIZONTE),
                ReminderType.INACTIVE_COMPANIES, ReminderPriority.LOW, ReminderStatus.PENDING,
                "Compañía inactiva",
                "La compañía se encuentra inactiva y no puede operar.",
                "COMPANY", companies.get(DemoSeedCatalog.HORIZONTE).getId());
    }

    private int addReminder(
            int sequence,
            UserEntity user,
            CompanyEntity company,
            ReminderType type,
            ReminderPriority priority,
            ReminderStatus status,
            String title,
            String message,
            String referenceType,
            UUID referenceId
    ) {
        ReminderEntity reminder = new ReminderEntity();
        reminder.setUser(user);
        reminder.setCompany(company);
        reminder.setReminderType(type);
        reminder.setPriority(priority);
        reminder.setStatus(status);
        reminder.setTitle(title);
        reminder.setMessage(message);
        reminder.setReferenceType(referenceType);
        reminder.setReferenceId(referenceId);
        reminder.setGeneratedFor(LocalDate.now().minusDays(sequence % 4));
        reminder.setDedupKey("demo-" + user.getId() + "-" + type.name() + "-" + sequence);

        if (ReminderStatus.READ.equals(status)) {
            reminder.setReadAt(LocalDateTime.now().minusDays(1));
        }
        if (ReminderStatus.DISMISSED.equals(status)) {
            reminder.setDismissedAt(LocalDateTime.now().minusDays(1));
        }

        reminderRepository.saveAndFlush(reminder);
        return sequence + 1;
    }

    private void seedAuditLogs(
            Map<String, CompanyEntity> companies,
            Map<String, UserEntity> users,
            Map<String, LotEntity> lots,
            Map<String, ProductEntity> products,
            Map<String, ShipmentEntity> shipments,
            Map<String, ReceiptEntity> receipts
    ) {
        for (CompanySeed companySeed : DemoSeedCatalog.COMPANIES) {
            CompanyEntity company = companies.get(companySeed.key());
            UserEntity admin = defaultUser(users, companySeed.key());

            auditLogService.record(
                    "COMPANY_CREATED", "COMPANY", company.getId(), company.getId(), admin.getId(),
                    Map.of("name", company.getName(), "status", company.getStatus().name())
            );

            auditLogService.record(
                    "USER_CREATED", "USER", admin.getId(), company.getId(), admin.getId(),
                    Map.of("email", admin.getEmail(), "role", admin.getRole().name())
            );
        }

        ProductEntity product = products.get(productKey(DemoSeedCatalog.AGRO, "MANZANA-001"));
        UserEntity agroAdmin = defaultUser(users, DemoSeedCatalog.AGRO);
        LotEntity lot = lots.get("AGRO-MAN-001");
        ShipmentEntity shipment = shipments.get("SHIP-AGRO-LOG-001");
        ReceiptEntity receipt = receipts.get("REC-AGRO-LOG-001");

        auditLogService.record(
                "PRODUCT_CREATED", "PRODUCT", product.getId(), product.getCompany().getId(), agroAdmin.getId(),
                Map.of("sku", product.getSku(), "name", product.getName())
        );

        auditLogService.record(
                "LOT_CREATED", "LOT", lot.getId(), lot.getOriginCompany().getId(), agroAdmin.getId(),
                Map.of("lotCode", lot.getLotCode(), "initialQuantity", lot.getInitialQuantity().toPlainString())
        );

        auditLogService.record(
                "SHIPMENT_DISPATCHED", "SHIPMENT", shipment.getId(),
                shipment.getOriginCompany().getId(), shipment.getDispatchedBy().getId(),
                Map.of("shipmentCode", shipment.getShipmentCode(), "status", shipment.getStatus().name())
        );

        auditLogService.record(
                "RECEIPT_CREATED", "RECEIPT", receipt.getId(),
                receipt.getShipment().getDestinationCompany().getId(), receipt.getReceivedBy().getId(),
                Map.of("receiptCode", receipt.getReceiptCode(), "final", receipt.getFinalReceipt())
        );

        for (int i = 0; i < 6; i++) {
            CompanyEntity company = companies.get(DemoSeedCatalog.AGRO);
            auditLogService.record(
                    "DEMO_ACTIVITY", "SYSTEM", null, company.getId(), agroAdmin.getId(),
                    Map.of("sequence", i + 1, "message", "Actividad de demostración generada por el seed")
            );
        }
    }

    private void applyRelativeTimestamps() {
        entityManager.flush();

        updateTimestamps("companies", 45, 2);
        updateTimestamps("users", 40, 1);
        updateTimestamps("categories", 35, 3);
        updateTimestamps("products", 30, 2);
        updateTimestamps("lots", 15, 1);
        updateTimestamps("boxes", 12, 1);
        updateTimestamps("pallets", 11, 1);
        updateTimestamps("receipts", 5, 0);
        updateTimestamps("incidents", 7, 1);
        updateTimestamps("transformations", 6, 0);
        updateTimestamps("reminders", 4, 1);
        updateTimestamps("inventory_movements", 8, 0);
        updateTimestamps("audit_logs", 3, 0);

        for (ShipmentSeed seed : DemoSeedCatalog.SHIPMENTS) {
            jdbcTemplate.update(
                    "UPDATE shipments SET created_at = now() - (? * interval '1 day'), "
                            + "updated_at = now() - (? * interval '1 day') WHERE shipment_code = ?",
                    seed.createdDaysAgo(),
                    Math.max(0, seed.createdDaysAgo() - 1),
                    seed.shipmentCode()
            );
        }
    }

    private void updateTimestamps(String table, int createdDaysAgo, int updatedDaysAgo) {
        String sql = "UPDATE " + table + " SET created_at = now() - (? * interval '1 day')";

        if (updatedDaysAgo > 0) {
            sql += ", updated_at = now() - (? * interval '1 day')";
            jdbcTemplate.update(sql, createdDaysAgo, updatedDaysAgo);
        } else {
            jdbcTemplate.update(sql, createdDaysAgo);
        }
    }

    private CompanyEntity previousCompany(String companyKey, Map<String, CompanyEntity> companies) {
        if (DemoSeedCatalog.CARIBE.equals(companyKey)) {
            return companies.get(DemoSeedCatalog.AGRO);
        }
        if (DemoSeedCatalog.EMPAQUES.equals(companyKey)) {
            return companies.get(DemoSeedCatalog.LOGISTICA);
        }
        return null;
    }

    private UserEntity defaultUser(Map<String, UserEntity> users, String companyKey) {
        UserEntity user = users.get(userKey(companyKey, UserRole.ADMIN));

        if (user == null) {
            user = users.get(userKey(companyKey, UserRole.MANAGER));
        }
        if (user == null) {
            user = users.get(userKey(companyKey, UserRole.OPERATOR));
        }
        if (user == null) {
            throw new IllegalStateException("No demo user configured for company key " + companyKey);
        }

        return user;
    }

    private UserEntity user(Map<String, UserEntity> users, String companyKey, UserRole role) {
        UserEntity user = users.get(userKey(companyKey, role));
        return user != null ? user : defaultUser(users, companyKey);
    }

    private boolean isDispatched(ShipmentStatus status) {
        return status == ShipmentStatus.DISPATCHED
                || status == ShipmentStatus.PARTIALLY_RECEIVED
                || status == ShipmentStatus.RECEIVED
                || status == ShipmentStatus.DISCREPANCY;
    }

    private String userKey(String companyKey, UserRole role) {
        return companyKey + "|" + role.name();
    }

    private String categoryKey(String companyKey, String name) {
        return companyKey + "|" + name;
    }

    private String productKey(String companyKey, String sku) {
        return companyKey + "|" + sku;
    }
}
