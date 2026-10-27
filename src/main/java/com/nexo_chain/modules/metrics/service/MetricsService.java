package com.nexo_chain.modules.metrics.service;

import com.nexo_chain.modules.metrics.dto.MetricsOverviewDTO;
import com.nexo_chain.modules.metrics.dto.MetricsTrendPointDTO;

import java.util.List;
import java.util.UUID;

public interface MetricsService {

    MetricsOverviewDTO getOverview(UUID requestedCompanyId);

    List<MetricsTrendPointDTO> getTrends(int days, UUID requestedCompanyId);
}
