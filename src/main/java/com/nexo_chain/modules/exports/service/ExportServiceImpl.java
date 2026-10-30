package com.nexo_chain.modules.exports.service;

import com.nexo_chain.modules.audit_logs.entity.AuditLogEntity;
import com.nexo_chain.modules.audit_logs.repository.AuditLogRepository;
import com.nexo_chain.modules.incidents.entity.IncidentEntity;
import com.nexo_chain.modules.incidents.repository.IncidentRepository;
import com.nexo_chain.modules.inventory.entity.InventoryMovementEntity;
import com.nexo_chain.modules.inventory.repository.InventoryMovementRepository;
import com.nexo_chain.modules.lots.entity.LotEntity;
import com.nexo_chain.modules.lots.repository.LotRepository;
import com.nexo_chain.modules.products.entity.ProductEntity;
import com.nexo_chain.modules.products.repository.ProductRepository;
import com.nexo_chain.modules.shipments.entity.ShipmentEntity;
import com.nexo_chain.modules.shipments.repository.ShipmentRepository;
import com.nexo_chain.modules.traceability.service.TraceabilityService;
import com.nexo_chain.shared.security.CurrentUserService;
import jakarta.persistence.criteria.Predicate;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class ExportServiceImpl implements ExportService {

    private final CurrentUserService currentUserService;
    private final ProductRepository productRepository;
    private final LotRepository lotRepository;
    private final ShipmentRepository shipmentRepository;
    private final IncidentRepository incidentRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final AuditLogRepository auditLogRepository;
    private final TraceabilityService traceabilityService;

    public ExportServiceImpl(
            CurrentUserService currentUserService,
            ProductRepository productRepository,
            LotRepository lotRepository,
            ShipmentRepository shipmentRepository,
            IncidentRepository incidentRepository,
            InventoryMovementRepository inventoryMovementRepository,
            AuditLogRepository auditLogRepository,
            TraceabilityService traceabilityService
    ) {
        this.currentUserService = currentUserService;
        this.productRepository = productRepository;
        this.lotRepository = lotRepository;
        this.shipmentRepository = shipmentRepository;
        this.incidentRepository = incidentRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.auditLogRepository = auditLogRepository;
        this.traceabilityService = traceabilityService;
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> exportProducts(String format, Integer page, Integer size) {
        UUID companyFilter = currentUserService.isSuperAdmin() ? null : currentUserService.requireCurrentCompanyId();
        Specification<ProductEntity> spec = (root, query, cb) -> {
            if (companyFilter == null) return cb.conjunction();
            return cb.equal(root.get("company").get("id"), companyFilter);
        };
        List<ProductEntity> data = fetch(productRepository.findAll(spec, pageable(page, size)));
        String[] headers = {"SKU", "Name", "Description", "Category", "Company", "Active", "Created At"};
        List<String[]> rows = new ArrayList<>();
        for (ProductEntity p : data) {
            rows.add(new String[]{
                    safe(p.getSku()),
                    safe(p.getName()),
                    safe(p.getDescription()),
                    p.getCategory() != null ? safe(p.getCategory().getName()) : "",
                    p.getCompany() != null ? safe(p.getCompany().getName()) : "",
                    String.valueOf(p.getActive()),
                    String.valueOf(p.getCreatedAt())
            });
        }
        return buildResponse("products", format, headers, rows);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> exportLots(String format, Integer page, Integer size) {
        UUID companyFilter = currentUserService.isSuperAdmin() ? null : currentUserService.requireCurrentCompanyId();
        Specification<LotEntity> spec = (root, query, cb) -> {
            if (companyFilter == null) return cb.conjunction();
            return cb.equal(root.get("originCompany").get("id"), companyFilter);
        };
        List<LotEntity> data = fetch(lotRepository.findAll(spec, pageable(page, size)));
        String[] headers = {"Lot Code", "Product", "Origin Company", "Status", "Quality", "Initial Quantity", "Manufacture Date", "Expiration Date", "Created At"};
        List<String[]> rows = new ArrayList<>();
        for (LotEntity l : data) {
            rows.add(new String[]{
                    safe(l.getLotCode()),
                    l.getProduct() != null ? safe(l.getProduct().getName()) : "",
                    l.getOriginCompany() != null ? safe(l.getOriginCompany().getName()) : "",
                    String.valueOf(l.getStatus()),
                    String.valueOf(l.getQuality()),
                    String.valueOf(l.getInitialQuantity()),
                    String.valueOf(l.getManufactureDate()),
                    String.valueOf(l.getExpirationDate()),
                    String.valueOf(l.getCreatedAt())
            });
        }
        return buildResponse("lots", format, headers, rows);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> exportShipments(String format, Integer page, Integer size) {
        UUID companyFilter = currentUserService.isSuperAdmin() ? null : currentUserService.requireCurrentCompanyId();
        Specification<ShipmentEntity> spec = (root, query, cb) -> {
            if (companyFilter == null) return cb.conjunction();
            return cb.or(
                    cb.equal(root.get("originCompany").get("id"), companyFilter),
                    cb.equal(root.get("destinationCompany").get("id"), companyFilter)
            );
        };
        List<ShipmentEntity> data = fetch(shipmentRepository.findAll(spec, pageable(page, size)));
        String[] headers = {"Shipment Code", "Origin Company", "Destination Company", "Status", "Created At", "Dispatched At"};
        List<String[]> rows = new ArrayList<>();
        for (ShipmentEntity s : data) {
            rows.add(new String[]{
                    safe(s.getShipmentCode()),
                    s.getOriginCompany() != null ? safe(s.getOriginCompany().getName()) : "",
                    s.getDestinationCompany() != null ? safe(s.getDestinationCompany().getName()) : "",
                    String.valueOf(s.getStatus()),
                    String.valueOf(s.getCreatedAt()),
                    String.valueOf(s.getDispatchedAt())
            });
        }
        return buildResponse("shipments", format, headers, rows);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> exportIncidents(String format, Integer page, Integer size) {
        UUID companyFilter = currentUserService.isSuperAdmin() ? null : currentUserService.requireCurrentCompanyId();
        Specification<IncidentEntity> spec = (root, query, cb) -> {
            if (companyFilter == null) return cb.conjunction();
            return cb.equal(root.get("company").get("id"), companyFilter);
        };
        List<IncidentEntity> data = fetch(incidentRepository.findAll(spec, pageable(page, size)));
        String[] headers = {"Incident Code", "Company", "Type", "Severity", "Status", "Description", "Created At"};
        List<String[]> rows = new ArrayList<>();
        for (IncidentEntity i : data) {
            rows.add(new String[]{
                    safe(i.getIncidentCode()),
                    i.getCompany() != null ? safe(i.getCompany().getName()) : "",
                    String.valueOf(i.getIncidentType()),
                    String.valueOf(i.getSeverity()),
                    String.valueOf(i.getStatus()),
                    safe(i.getDescription()),
                    String.valueOf(i.getCreatedAt())
            });
        }
        return buildResponse("incidents", format, headers, rows);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> exportInventoryMovements(String format, Integer page, Integer size) {
        UUID companyFilter = currentUserService.isSuperAdmin() ? null : currentUserService.requireCurrentCompanyId();
        Specification<InventoryMovementEntity> spec = (root, query, cb) -> {
            if (companyFilter == null) return cb.conjunction();
            return cb.equal(root.get("company").get("id"), companyFilter);
        };
        List<InventoryMovementEntity> data = fetch(inventoryMovementRepository.findAll(spec, pageable(page, size)));
        String[] headers = {"Company", "Lot", "Type", "Quantity", "Created At", "Notes"};
        List<String[]> rows = new ArrayList<>();
        for (InventoryMovementEntity m : data) {
            rows.add(new String[]{
                    m.getCompany() != null ? safe(m.getCompany().getName()) : "",
                    m.getLot() != null ? safe(m.getLot().getLotCode()) : "",
                    String.valueOf(m.getMovementType()),
                    String.valueOf(m.getQuantity()),
                    String.valueOf(m.getCreatedAt()),
                    safe(m.getNotes())
            });
        }
        return buildResponse("inventory-movements", format, headers, rows);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> exportAuditLogs(String format, Integer page, Integer size) {
        UUID companyFilter = currentUserService.isSuperAdmin() ? null : currentUserService.requireCurrentCompanyId();
        Specification<AuditLogEntity> spec = (root, query, cb) -> {
            if (companyFilter == null) return cb.conjunction();
            return cb.equal(root.get("company").get("id"), companyFilter);
        };
        List<AuditLogEntity> data = fetch(auditLogRepository.findAll(spec, pageable(page, size)));
        String[] headers = {"Action", "Entity Type", "Entity Id", "Company", "User", "Created At", "Details"};
        List<String[]> rows = new ArrayList<>();
        for (AuditLogEntity a : data) {
            rows.add(new String[]{
                    safe(a.getAction()),
                    safe(a.getEntityType()),
                    String.valueOf(a.getEntityId()),
                    a.getCompany() != null ? safe(a.getCompany().getName()) : "",
                    a.getUser() != null ? safe(a.getUser().getFullName()) : "",
                    String.valueOf(a.getCreatedAt()),
                    String.valueOf(a.getDetails())
            });
        }
        return buildResponse("audit-logs", format, headers, rows);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> exportLotTraceability(UUID lotId, String format) {
        var traceability = traceabilityService.getLotTraceability(lotId);
        String[] headers = {"Occurred At", "Type", "Title", "Description"};
        List<String[]> rows = new ArrayList<>();
        for (var event : traceability.timeline()) {
            rows.add(new String[]{
                    String.valueOf(event.occurredAt()),
                    safe(event.type()),
                    safe(event.title()),
                    safe(event.description())
            });
        }
        return buildResponse("traceability-lot-" + lotId, format, headers, rows);
    }

    private <T> List<T> fetch(Object result) {
        if (result instanceof Page<?> page) {
            return (List<T>) page.getContent();
        }
        if (result instanceof List<?> list) {
            return (List<T>) list;
        }
        return List.of();
    }

    private Pageable pageable(Integer page, Integer size) {
        if (page != null && size != null && page >= 0 && size > 0) {
            return PageRequest.of(page, size);
        }
        return PageRequest.of(0, 1000);
    }

    private String safe(Object value) {
        return value == null ? "" : String.valueOf(value).replace("\r", " ").replace("\n", " ");
    }

    private ResponseEntity<byte[]> buildResponse(String name, String format, String[] headers, List<String[]> rows) {
        String normalized = format == null ? "csv" : format.toLowerCase();
        byte[] body;
        String contentType;
        String extension;

        if ("xlsx".equals(normalized) || "excel".equals(normalized)) {
            body = toExcel(headers, rows);
            contentType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            extension = "xlsx";
        } else if ("pdf".equals(normalized)) {
            body = toPdf(name, headers, rows);
            contentType = "application/pdf";
            extension = "pdf";
        } else {
            body = toCsv(headers, rows);
            contentType = "text/csv; charset=UTF-8";
            extension = "csv";
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + name + "." + extension + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(body);
    }

    private byte[] toCsv(String[] headers, List<String[]> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.join(",", escapeCsv(headers))).append("\n");
        for (String[] row : rows) {
            sb.append(String.join(",", escapeCsv(row))).append("\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String[] escapeCsv(String[] values) {
        String[] escaped = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            String value = values[i] == null ? "" : values[i];
            if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
                value = "\"" + value.replace("\"", "\"\"") + "\"";
            }
            escaped[i] = value;
        }
        return escaped;
    }

    private byte[] toExcel(String[] headers, List<String[]> rows) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Export");
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }
            int rowIndex = 1;
            for (String[] row : rows) {
                Row excelRow = sheet.createRow(rowIndex++);
                for (int i = 0; i < row.length; i++) {
                    excelRow.createCell(i).setCellValue(row[i]);
                }
            }
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private byte[] toPdf(String title, String[] headers, List<String[]> rows) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();
            document.add(new Paragraph(title));
            document.add(new Paragraph(" "));
            PdfPTable table = new PdfPTable(headers.length);
            for (String header : headers) {
                table.addCell(header);
            }
            for (String[] row : rows) {
                for (String value : row) {
                    table.addCell(value);
                }
            }
            document.add(table);
            document.close();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
