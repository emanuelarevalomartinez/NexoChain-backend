package com.nexo_chain.modules.inventory.service;

import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.inventory.dto.CreateInventoryAdjustmentDTO;
import com.nexo_chain.modules.inventory.entity.InventoryBalanceEntity;
import com.nexo_chain.modules.inventory.entity.InventoryMovementEntity;
import com.nexo_chain.modules.inventory.enums.InventoryMovementType;
import com.nexo_chain.modules.inventory.repository.InventoryBalanceRepository;
import com.nexo_chain.modules.inventory.repository.InventoryMovementRepository;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.repository.LotRepository;
import com.nexo_chain.modules.users.repository.UserRepository;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.security.CurrentUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

    @Mock
    private InventoryMovementRepository inventoryMovementRepository;

    @Mock
    private InventoryBalanceRepository inventoryBalanceRepository;

    @Mock
    private LotRepository lotRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    private CompanyEntity company;
    private LotEntity lot;

    @BeforeEach
    void setUp() {
        company = new CompanyEntity();
        company.setId(UUID.randomUUID());
        company.setName("Origin company");

        lot = new LotEntity();
        lot.setId(UUID.randomUUID());
        lot.setLotCode("LOT-TEST");
        lot.setOriginCompany(company);
        lot.setInitialQuantity(new BigDecimal("10.0000"));
    }

    @Test
    void registerLotCreatedAddsPositiveMovementAndBalance() {
        when(inventoryMovementRepository.save(any(InventoryMovementEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(inventoryBalanceRepository.findByCompanyIdAndLotId(company.getId(), lot.getId()))
                .thenReturn(Optional.empty());
        when(inventoryBalanceRepository.save(any(InventoryBalanceEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        inventoryService.registerLotCreated(lot, UUID.randomUUID());

        ArgumentCaptor<InventoryMovementEntity> movementCaptor =
                ArgumentCaptor.forClass(InventoryMovementEntity.class);
        verify(inventoryMovementRepository).save(movementCaptor.capture());
        assertThat(movementCaptor.getValue().getMovementType()).isEqualTo(InventoryMovementType.LOT_CREATED);
        assertThat(movementCaptor.getValue().getQuantity()).isEqualByComparingTo("10.0000");

        ArgumentCaptor<InventoryBalanceEntity> balanceCaptor =
                ArgumentCaptor.forClass(InventoryBalanceEntity.class);
        verify(inventoryBalanceRepository).save(balanceCaptor.capture());
        assertThat(balanceCaptor.getValue().getQuantityAvailable()).isEqualByComparingTo("10.0000");
    }

    @Test
    void dispatchOutSubtractsStockAndKeepsBalanceInSync() {
        InventoryBalanceEntity balance = balance("5.0000");

        when(inventoryMovementRepository.save(any(InventoryMovementEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(inventoryBalanceRepository.findByCompanyIdAndLotId(company.getId(), lot.getId()))
                .thenReturn(Optional.of(balance));
        when(inventoryBalanceRepository.save(any(InventoryBalanceEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        inventoryService.registerDispatchOut(
                company,
                lot,
                new BigDecimal("2.0000"),
                UUID.randomUUID(),
                "Shipment SHP-TEST",
                UUID.randomUUID()
        );

        ArgumentCaptor<InventoryMovementEntity> movementCaptor =
                ArgumentCaptor.forClass(InventoryMovementEntity.class);
        verify(inventoryMovementRepository).save(movementCaptor.capture());
        assertThat(movementCaptor.getValue().getMovementType()).isEqualTo(InventoryMovementType.DISPATCH_OUT);
        assertThat(movementCaptor.getValue().getQuantity()).isEqualByComparingTo("-2.0000");
        assertThat(balance.getQuantityAvailable()).isEqualByComparingTo("3.0000");
    }

    @Test
    void dispatchOutRejectsInsufficientStockWithoutChangingBalance() {
        InventoryBalanceEntity balance = balance("1.0000");

        when(inventoryMovementRepository.save(any(InventoryMovementEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(inventoryBalanceRepository.findByCompanyIdAndLotId(company.getId(), lot.getId()))
                .thenReturn(Optional.of(balance));

        assertThatThrownBy(() -> inventoryService.registerDispatchOut(
                company,
                lot,
                new BigDecimal("2.0000"),
                UUID.randomUUID(),
                "Shipment SHP-TEST",
                UUID.randomUUID()
        )).isInstanceOf(ApplicationException.class);

        assertThat(balance.getQuantityAvailable()).isEqualByComparingTo("1.0000");
        verify(inventoryBalanceRepository, never()).save(any(InventoryBalanceEntity.class));
    }

    @Test
    void adjustmentUsesTokenCompanyForNonSuperAdmin() {
        CompanyEntity tokenCompany = new CompanyEntity();
        tokenCompany.setId(UUID.randomUUID());
        tokenCompany.setName("Destination company");

        UUID userId = UUID.randomUUID();
        InventoryBalanceEntity balance = balance("3.0000");
        balance.setCompany(tokenCompany);

        when(lotRepository.findById(lot.getId())).thenReturn(Optional.of(lot));
        when(currentUserService.isSuperAdmin()).thenReturn(false);
        when(currentUserService.requireCurrentCompanyId()).thenReturn(tokenCompany.getId());
        when(currentUserService.getCurrentUserId()).thenReturn(userId);
        when(inventoryBalanceRepository.existsByCompanyIdAndLotId(tokenCompany.getId(), lot.getId()))
                .thenReturn(true);
        when(companyRepository.findById(tokenCompany.getId())).thenReturn(Optional.of(tokenCompany));
        when(inventoryMovementRepository.save(any(InventoryMovementEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(inventoryBalanceRepository.findByCompanyIdAndLotId(tokenCompany.getId(), lot.getId()))
                .thenReturn(Optional.of(balance));
        when(inventoryBalanceRepository.save(any(InventoryBalanceEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        inventoryService.registerAdjustment(new CreateInventoryAdjustmentDTO(
                null,
                lot.getId(),
                new BigDecimal("1.0000"),
                "Cycle count"
        ));

        verify(currentUserService).assertCompanyAccess(tokenCompany.getId());

        ArgumentCaptor<InventoryMovementEntity> movementCaptor =
                ArgumentCaptor.forClass(InventoryMovementEntity.class);
        verify(inventoryMovementRepository).save(movementCaptor.capture());
        assertThat(movementCaptor.getValue().getCompany().getId()).isEqualTo(tokenCompany.getId());
        assertThat(movementCaptor.getValue().getMovementType()).isEqualTo(InventoryMovementType.ADJUSTMENT);
        assertThat(movementCaptor.getValue().getQuantity()).isEqualByComparingTo("1.0000");
        assertThat(balance.getQuantityAvailable()).isEqualByComparingTo("4.0000");

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> detailsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(auditLogService).record(
                eq("INVENTORY_ADJUSTED"),
                eq("INVENTORY_MOVEMENT"),
                eq(lot.getId()),
                eq(tokenCompany.getId()),
                eq(userId),
                detailsCaptor.capture()
        );
        assertThat(detailsCaptor.getValue()).containsEntry("lotCode", "LOT-TEST");
    }

    private InventoryBalanceEntity balance(String quantity) {
        InventoryBalanceEntity balance = new InventoryBalanceEntity();
        balance.setId(UUID.randomUUID());
        balance.setCompany(company);
        balance.setLot(lot);
        balance.setQuantityAvailable(new BigDecimal(quantity));
        return balance;
    }
}
