package com.nexo_chain.modules.companies.service;

import com.nexo_chain.modules.auth.dto.RegisterCompanyDTO;
import com.nexo_chain.modules.companies.dto.*;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.enums.CompanyStatus;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.companies.repository.specifications.CompanySpecifications;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.modules.categories.repository.CategoryRepository;
import com.nexo_chain.modules.lots.repository.LotRepository;
import com.nexo_chain.modules.products.repository.ProductRepository;
import com.nexo_chain.modules.users.repository.UserRepository;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.security.CurrentUserService;
import com.nexo_chain.shared.security.CurrentUserService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final LotRepository lotRepository;
    private final CurrentUserService currentUserService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public CompanyResponseDTO registerCompany(RegisterCompanyDTO registerCompanyDTO) {

        verifyNameUniqueness(registerCompanyDTO.name(), null);
        verifyTaxIdentifierUniqueness(registerCompanyDTO.taxIdentifier(), null);
        verifyEmailUniqueness(registerCompanyDTO.email(), null);
        verifyPhoneUniqueness(registerCompanyDTO.phone(), null);

        CompanyEntity newCompany = new CompanyEntity();
        newCompany.setName(registerCompanyDTO.name());
        newCompany.setTaxIdentifier(registerCompanyDTO.taxIdentifier());
        newCompany.setEmail(registerCompanyDTO.email());
        newCompany.setPhone(registerCompanyDTO.phone());
        newCompany.setAddress(registerCompanyDTO.address());
        newCompany.setStatus(CompanyStatus.INACTIVE);

        CompanyEntity companySaved = this.companyRepository.save(newCompany);

        auditLogService.record(
                "COMPANY_REGISTERED",
                "COMPANY",
                companySaved.getId(),
                companySaved.getId(),
                null,
                Map.of(
                        "name", companySaved.getName(),
                        "taxIdentifier", companySaved.getTaxIdentifier(),
                        "status", companySaved.getStatus().name()
                )
        );

        return CompanyResponseDTO.fromEntity(companySaved);
    }

    @Override
    @Transactional
    public CompanyResponseDTO createCompany(CreateCompanyDTO createCompanyDTO) {

        verifyNameUniqueness(createCompanyDTO.name(), null);
        verifyTaxIdentifierUniqueness(createCompanyDTO.taxIdentifier(), null);
        verifyEmailUniqueness(createCompanyDTO.email(), null);
        verifyPhoneUniqueness(createCompanyDTO.phone(), null);

        CompanyEntity newCompany = new CompanyEntity();
        newCompany.setName(createCompanyDTO.name());
        newCompany.setTaxIdentifier(createCompanyDTO.taxIdentifier());
        newCompany.setEmail(createCompanyDTO.email());
        newCompany.setPhone(createCompanyDTO.phone());
        newCompany.setAddress(createCompanyDTO.address());
        newCompany.setStatus(createCompanyDTO.status());

        CompanyEntity companySaved = this.companyRepository.save(newCompany);

        auditLogService.record(
                "COMPANY_CREATED",
                "COMPANY",
                companySaved.getId(),
                companySaved.getId(),
                currentUserService.getCurrentUserId(),
                Map.of(
                        "name", companySaved.getName(),
                        "taxIdentifier", companySaved.getTaxIdentifier(),
                        "status", companySaved.getStatus().name()
                )
        );

        return CompanyResponseDTO.fromEntity(companySaved);
    }

    @Override
    @Transactional
    public CompanyResponseDTO updateCompany(UUID id, UpdateCompanyDTO updateCompanyDTO) {

        CompanyEntity findCompany = this.findCompanyEntityById(id);

        String previousName = findCompany.getName();
        String previousTaxIdentifier = findCompany.getTaxIdentifier();
        String previousEmail = findCompany.getEmail();
        String previousPhone = findCompany.getPhone();
        String previousAddress = findCompany.getAddress();
        String previousStatus = findCompany.getStatus().name();

        if (updateCompanyDTO.name() != null && !updateCompanyDTO.name().equals(findCompany.getName())) {
            verifyNameUniqueness(updateCompanyDTO.name(), id);
            findCompany.setName(updateCompanyDTO.name());
        }

        if (updateCompanyDTO.taxIdentifier() != null && !updateCompanyDTO.taxIdentifier().equals(findCompany.getTaxIdentifier())) {
            verifyTaxIdentifierUniqueness(updateCompanyDTO.taxIdentifier(), id);
            findCompany.setTaxIdentifier(updateCompanyDTO.taxIdentifier());
        }

        if (updateCompanyDTO.email() != null && !updateCompanyDTO.email().equals(findCompany.getEmail())) {
            verifyEmailUniqueness(updateCompanyDTO.email(), id);
            findCompany.setEmail(updateCompanyDTO.email());
        }

        if (updateCompanyDTO.phone() != null && !updateCompanyDTO.phone().equals(findCompany.getPhone())) {
            verifyPhoneUniqueness(updateCompanyDTO.phone(), id);
            findCompany.setPhone(updateCompanyDTO.phone());
        }

        if (updateCompanyDTO.address() != null) {
            findCompany.setAddress(updateCompanyDTO.address());
        }

        if (updateCompanyDTO.status() != null) {
            findCompany.setStatus(updateCompanyDTO.status());
        }

        CompanyEntity companyUpdated = this.companyRepository.save(findCompany);

        auditLogService.record(
                "COMPANY_UPDATED",
                "COMPANY",
                companyUpdated.getId(),
                companyUpdated.getId(),
                currentUserService.getCurrentUserId(),
                new LinkedHashMap<>() {{
                    put("previousName", previousName);
                    put("name", companyUpdated.getName());
                    put("previousTaxIdentifier", previousTaxIdentifier);
                    put("taxIdentifier", companyUpdated.getTaxIdentifier());
                    put("previousEmail", previousEmail);
                    put("email", companyUpdated.getEmail());
                    put("previousPhone", previousPhone);
                    put("phone", companyUpdated.getPhone());
                    put("previousAddress", previousAddress);
                    put("address", companyUpdated.getAddress());
                    put("previousStatus", previousStatus);
                    put("status", companyUpdated.getStatus().name());
                }}
        );

        return CompanyResponseDTO.fromEntity(companyUpdated);
    }

    @Override
    public PageResponse<CompanyResponseDTO> findAllCompanies(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<CompanyEntity> result = companyRepository.findAllCompaniesPaged(pageable);

        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(CompanyResponseDTO::fromEntity)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Override
    public PageResponse<CompanyResponseDTO> searchCompanies(int page, int size, boolean ascending, String searchTerm) {

        Specification<CompanyEntity> spec = Specification
                .where(CompanySpecifications.isActive())
                .and(CompanySpecifications.hasName(searchTerm));

        Sort sort = Sort.by(
                ascending ? Sort.Direction.ASC : Sort.Direction.DESC,
                "name"
        );

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<CompanyEntity> result = companyRepository.findAll(spec, pageable);

        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(CompanyResponseDTO::fromEntity)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Override
    public CompanyResponseDTO findCompanyById(UUID id) {

        CompanyEntity findCompany = this.findCompanyEntityById(id);
        return CompanyResponseDTO.fromEntity(findCompany);
    }

    @Override
    public CompanyEntity findCompanyEntityById(UUID id) {

        return this.companyRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.COMPANY_NOT_FOUND_ID, id));
    }

    @Override
    @Transactional
    public void deleteCompany(UUID id) {
        CompanyEntity company = this.findCompanyEntityById(id);

        if (userRepository.existsByCompanyId(id)
                || categoryRepository.existsByCompanyId(id)
                || productRepository.existsByCompanyId(id)
                || lotRepository.existsByOriginCompanyId(id)) {
            throw new ApplicationException(ErrorMessage.COMPANY_HAS_DEPENDENCIES, id);
        }

        String name = company.getName();
        String taxIdentifier = company.getTaxIdentifier();

        companyRepository.deleteById(company.getId());

        auditLogService.record(
                "COMPANY_DELETED",
                "COMPANY",
                id,
                null,
                currentUserService.getCurrentUserId(),
                Map.of(
                        "name", name,
                        "taxIdentifier", taxIdentifier
                )
        );
    }

    private void verifyNameUniqueness(String name, UUID currentId) {
        companyRepository.findByName(name)
                .filter(c -> !c.getId().equals(currentId))
                .ifPresent(c -> {
                    throw new ApplicationException(ErrorMessage.COMPANY_NAME_CONFLICT, name);
                });
    }

    private void verifyTaxIdentifierUniqueness(String taxIdentifier, UUID currentId) {
        companyRepository.findByTaxIdentifier(taxIdentifier)
                .filter(c -> !c.getId().equals(currentId))
                .ifPresent(c -> {
                    throw new ApplicationException(ErrorMessage.COMPANY_TAX_IDENTIFIER_CONFLICT, taxIdentifier);
                });
    }

    private void verifyEmailUniqueness(String email, UUID currentId) {
        companyRepository.findByEmail(email)
                .filter(c -> !c.getId().equals(currentId))
                .ifPresent(c -> {
                    throw new ApplicationException(ErrorMessage.COMPANY_EMAIL_CONFLICT, email);
                });
    }

    private void verifyPhoneUniqueness(String phone, UUID currentId) {
        companyRepository.findByPhone(phone)
                .filter(c -> !c.getId().equals(currentId))
                .ifPresent(c -> {
                    throw new ApplicationException(ErrorMessage.COMPANY_PHONE_CONFLICT, phone);
                });
    }
}
