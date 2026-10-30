package com.nexo_chain.modules.companies.service;

import com.nexo_chain.modules.auth.dto.RegisterCompanyDTO;
import com.nexo_chain.modules.companies.dto.*;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.users.dto.UserResponseDTO;
import com.nexo_chain.shared.response.PageResponse;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface CompanyService {
    CompanyResponseDTO registerCompany(RegisterCompanyDTO registerCompanyDTO);
    CompanyResponseDTO createCompany(CreateCompanyDTO createCompanyDTO);
    CompanyResponseDTO updateCompany(UUID id, UpdateCompanyDTO updateCompanyDTO);
    PageResponse<CompanyResponseDTO> findAllCompanies(int page, int size);
    PageResponse<CompanyResponseDTO> searchCompanies(int page, int size, boolean ascending, String searchTerm);
    CompanyResponseDTO findCompanyById(UUID id);
    CompanyEntity findCompanyEntityById(UUID id);

    PageResponse<UserResponseDTO> findUsersByCompany(UUID companyId, int page, int size);

    CompanyResponseDTO uploadCompanyImage(UUID id, MultipartFile file);
    CompanyResponseDTO deleteCompanyImage(UUID id);
    Resource loadCompanyImage(UUID id);

    void deleteCompany(UUID id);

}
