package com.nexo_chain.modules.metrics.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.nexo_chain.modules.metrics.dto.MetricsOverviewDTO;
import com.nexo_chain.modules.metrics.dto.MetricsTrendPointDTO;
import com.nexo_chain.modules.metrics.service.MetricsService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Metrics", description = "General indicators and trends for dashboards.")
@RestController
@RequestMapping("/metrics")
@AllArgsConstructor
public class MetricsController {

    private final MetricsService metricsService;

    @GetMapping("/overview")
    @Operation(summary = "Get metrics overview", description = "Get metrics overview. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<MetricsOverviewDTO>> getOverview(
            @RequestParam(required = false) UUID companyId
    ) {

        MetricsOverviewDTO overview = metricsService.getOverview(companyId);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, overview);
    }

    @GetMapping("/trends")
    @Operation(summary = "Get activity trends", description = "Get activity trends. Successful response documented; errors use the standard API response format.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Operation successful")
    public ResponseEntity<ApiResponse<List<MetricsTrendPointDTO>>> getTrends(
            @RequestParam(defaultValue = "7") int days,
            @RequestParam(required = false) UUID companyId
    ) {

        List<MetricsTrendPointDTO> trends = metricsService.getTrends(days, companyId);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, trends);
    }
}
