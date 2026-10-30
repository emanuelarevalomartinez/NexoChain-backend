package com.nexo_chain.modules.companies.controller;

import com.nexo_chain.modules.companies.dto.*;
import com.nexo_chain.modules.companies.service.CompanyService;
import com.nexo_chain.modules.users.dto.UserResponseDTO;
import com.nexo_chain.shared.response.ApiResponse;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.response.ResponseHandler;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/companies")
@AllArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @PostMapping
    public ResponseEntity<ApiResponse<CompanyResponseDTO>> createCompany(
            @Valid @RequestBody CreateCompanyDTO createCompanyDTO
    ) {

        CompanyResponseDTO company = companyService.createCompany(createCompanyDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Successfully created company",
                company
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CompanyResponseDTO>>> findAllCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<CompanyResponseDTO> companies = companyService.findAllCompanies(page, size);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                companies
        );
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<CompanyResponseDTO>>> searchCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "true") boolean ascending,
            @RequestParam(required = true) String searchTerm
    ) {

        PageResponse<CompanyResponseDTO> companies = companyService.searchCompanies(page, size, ascending, searchTerm);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                companies
        );
    }

    @GetMapping("{id}/image")
    public ResponseEntity<Resource> findCompanyImage(@PathVariable UUID id) {

        Resource image = companyService.loadCompanyImage(id);
        MediaType mediaType = MediaTypeFactory.getMediaType(image)
                .orElse(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(image);
    }

    @PostMapping(value = "{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CompanyResponseDTO>> uploadCompanyImage(
            @PathVariable UUID id,
            @RequestPart("file") MultipartFile file
    ) {

        CompanyResponseDTO company = companyService.uploadCompanyImage(id, file);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Company image uploaded successfully",
                company
        );
    }

    @DeleteMapping("{id}/image")
    public ResponseEntity<ApiResponse<CompanyResponseDTO>> deleteCompanyImage(@PathVariable UUID id) {

        CompanyResponseDTO company = companyService.deleteCompanyImage(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Company image deleted successfully",
                company
        );
    }

    @GetMapping("{id}/users")
    public ResponseEntity<ApiResponse<PageResponse<UserResponseDTO>>> findCompanyUsers(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        PageResponse<UserResponseDTO> users = companyService.findUsersByCompany(id, page, size);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                users
        );
    }

    @GetMapping("{id}")
    public ResponseEntity<ApiResponse<CompanyResponseDTO>> findCompanyById(@PathVariable UUID id) {

        CompanyResponseDTO company = companyService.findCompanyById(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                null,
                company
        );
    }

    @PutMapping("{id}")
    public ResponseEntity<ApiResponse<CompanyResponseDTO>> updateCompany(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCompanyDTO updateCompanyDTO
    ) {

        CompanyResponseDTO companyUpdated = companyService.updateCompany(id, updateCompanyDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Company updated successfully",
                companyUpdated
        );
    }

    @DeleteMapping("{id}")
    public ResponseEntity<ApiResponse<Boolean>> deleteCompanyById(@PathVariable UUID id) {

        companyService.deleteCompany(id);

        return ResponseHandler.generateResponse(
                HttpStatus.OK,
                "Successfully delete company",
                null
        );
    }
}
