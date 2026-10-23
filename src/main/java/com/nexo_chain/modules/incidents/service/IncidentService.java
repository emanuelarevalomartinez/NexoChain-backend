package com.nexo_chain.modules.incidents.service;

import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.incidents.dto.CreateIncidentDTO;
import com.nexo_chain.modules.incidents.dto.IncidentResponseDTO;
import com.nexo_chain.modules.incidents.dto.IncidentSearchParams;
import com.nexo_chain.modules.incidents.dto.ResolveIncidentDTO;
import com.nexo_chain.modules.incidents.dto.UpdateIncidentDTO;
import com.nexo_chain.modules.incidents.enums.IncidentSeverity;
import com.nexo_chain.modules.incidents.enums.IncidentType;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.receipts.entity.ReceiptEntity;
import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import com.nexo_chain.shared.response.PageResponse;

import java.util.UUID;

public interface IncidentService {

    IncidentResponseDTO createIncident(CreateIncidentDTO createIncidentDTO);

    IncidentResponseDTO updateIncident(UUID id, UpdateIncidentDTO updateIncidentDTO);

    IncidentResponseDTO resolveIncident(UUID id, ResolveIncidentDTO resolveIncidentDTO);

    IncidentResponseDTO findIncidentById(UUID id);

    PageResponse<IncidentResponseDTO> findAllIncidents(int page, int size);

    PageResponse<IncidentResponseDTO> searchIncidents(IncidentSearchParams params);

    IncidentResponseDTO createAutomaticIncident(
            CompanyEntity company,
            LotEntity lot,
            ShipmentEntity shipment,
            ReceiptEntity receipt,
            IncidentType incidentType,
            IncidentSeverity severity,
            String description,
            UUID reportedBy
    );
}
