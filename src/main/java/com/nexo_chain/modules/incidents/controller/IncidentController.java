package com.nexo_chain.modules.incidents.controller;

import com.nexo_chain.modules.incidents.dto.*;
import com.nexo_chain.modules.incidents.enums.IncidentSeverity;
import com.nexo_chain.modules.incidents.enums.IncidentStatus;
import com.nexo_chain.modules.incidents.enums.IncidentType;
import com.nexo_chain.modules.incidents.service.IncidentService;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/incidents")
@AllArgsConstructor
public class IncidentController {

    private final IncidentService incidentService;

    @PostMapping
    public ResponseEntity<ApiResponse<IncidentResponseDTO>> createIncident(
            @Valid @RequestBody CreateIncidentDTO createIncidentDTO
    ) {

        IncidentResponseDTO incident = incidentService.createIncident(createIncidentDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Incident created successfully",
                incident
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<IncidentResponseDTO>>> findAllIncidents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<IncidentResponseDTO> incidents = incidentService.findAllIncidents(page, size);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, incidents);
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<IncidentResponseDTO>>> searchIncidents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "false") boolean ascending,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) IncidentStatus status,
            @RequestParam(required = false) IncidentSeverity severity,
            @RequestParam(required = false) IncidentType type,
            @RequestParam(required = false) UUID lotId,
            @RequestParam(required = false) UUID shipmentId
    ) {

        IncidentSearchParams params = new IncidentSearchParams(
                page, size, ascending, searchTerm, status, severity, type, lotId, shipmentId
        );

        PageResponse<IncidentResponseDTO> incidents = incidentService.searchIncidents(params);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, incidents);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<IncidentResponseDTO>> findIncidentById(@PathVariable UUID id) {

        IncidentResponseDTO incident = incidentService.findIncidentById(id);

        return ResponseHandler.generateResponse(HttpStatus.OK, null, incident);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<IncidentResponseDTO>> updateIncident(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateIncidentDTO updateIncidentDTO
    ) {

        IncidentResponseDTO incident = incidentService.updateIncident(id, updateIncidentDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Incident updated successfully",
                incident
        );
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<ApiResponse<IncidentResponseDTO>> resolveIncident(
            @PathVariable UUID id,
            @Valid @RequestBody ResolveIncidentDTO resolveIncidentDTO
    ) {

        IncidentResponseDTO incident = incidentService.resolveIncident(id, resolveIncidentDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Incident resolved successfully",
                incident
        );
    }
}
