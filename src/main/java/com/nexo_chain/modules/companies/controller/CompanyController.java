package com.nexo_chain.modules.companies.controller;

import com.nexo_chain.modules.companies.dto.*;
import com.nexo_chain.modules.companies.service.CompanyService;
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
@RequestMapping("/companies")
@AllArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<CompanyResponseDTO>> registerCompany(
            @Valid @RequestBody CreateCompanyDTO createCompanyDTO
    ) {

        CompanyResponseDTO company = companyService.registerCompany(createCompanyDTO);

        return ResponseHandler.generateResponse(
                HttpStatus.CREATED,
                "Company registered successfully.",
                company
        );
    }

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
