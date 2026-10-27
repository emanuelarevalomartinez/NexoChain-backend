package com.nexo_chain.modules.metrics.dto;

import java.time.LocalDate;

public record MetricsTrendPointDTO(
        LocalDate date,
        long users,
        long companies,
        long products,
        long lots,
        long shipments,
        long incidents,
        long auditLogs
) {
}
