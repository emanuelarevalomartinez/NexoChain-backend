package com.nexo_chain.modules.metrics.dto;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

public record MetricsOverviewDTO(
        LocalDate generatedAt,
        String scope,
        UUID companyId,
        UserMetrics users,
        CompanyMetrics companies,
        CatalogMetrics catalog,
        LotMetrics lots,
        PackagingMetrics packaging,
        ShipmentMetrics shipments,
        ReceiptMetrics receipts,
        TransformationMetrics transformations,
        IncidentMetrics incidents,
        AuditMetrics audit,
        ReminderMetrics reminders,
        InventoryMetrics inventory,
        ActivityMetrics recentActivity
) {

    public record UserMetrics(
            long total,
            Map<String, Long> byRole,
            long active,
            long inactive
    ) {
    }

    public record CompanyMetrics(
            long total,
            long active,
            long inactive
    ) {
    }

    public record CatalogMetrics(
            long products,
            long activeProducts,
            long categories
    ) {
    }

    public record LotMetrics(
            long total,
            Map<String, Long> byStatus
    ) {
    }

    public record PackagingMetrics(
            long boxes,
            long pallets
    ) {
    }

    public record ShipmentMetrics(
            long total,
            Map<String, Long> byStatus
    ) {
    }

    public record ReceiptMetrics(
            long total
    ) {
    }

    public record TransformationMetrics(
            long total
    ) {
    }

    public record IncidentMetrics(
            long total,
            Map<String, Long> byStatus,
            Map<String, Long> bySeverity
    ) {
    }

    public record AuditMetrics(
            long total
    ) {
    }

    public record ReminderMetrics(
            long total,
            long pending,
            long read,
            long dismissed
    ) {
    }

    public record InventoryMetrics(
            long movements,
            java.math.BigDecimal totalAvailableBalance,
            long balances
    ) {
    }

    public record ActivityMetrics(
            long usersLast7Days,
            long companiesLast7Days,
            long productsLast7Days,
            long lotsLast7Days,
            long shipmentsLast7Days,
            long incidentsLast7Days,
            long auditLogsLast7Days
    ) {
    }
}
