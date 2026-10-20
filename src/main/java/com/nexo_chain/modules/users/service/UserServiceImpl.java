package com.nexo_chain.modules.users.service;

import com.nexo_chain.config.security.JwtGenerator;
import com.nexo_chain.modules.auth.dto.LoginResponseDTO;
import com.nexo_chain.modules.auth.dto.LoginUserDTO;
import com.nexo_chain.modules.auth.service.RefreshTokenService;
import com.nexo_chain.modules.companies.entity.CompanyEntity;
import com.nexo_chain.modules.companies.enums.CompanyStatus;
import com.nexo_chain.modules.companies.repository.CompanyRepository;
import com.nexo_chain.modules.users.dto.*;
import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.modules.users.enums.UserRole;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import com.nexo_chain.modules.auth.dto.RegisterUserDTO;
import com.nexo_chain.modules.users.repository.UserRepository;
import com.nexo_chain.modules.users.repository.specifications.UserSpecifications;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.security.CurrentUserService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JwtGenerator jwtGenerator;
    private final RefreshTokenService refreshTokenService;
    private final CompanyRepository companyRepository;
    private final CurrentUserService currentUserService;

    @Override
    public void registerUser(RegisterUserDTO registerUserDto) {

        if (userRepository.findByFullName(registerUserDto.fullName()).isPresent()) {
            throw new ApplicationException(ErrorMessage.USERNAME_CONFLICT, "");
        }

        if (userRepository.findByEmail(registerUserDto.email()).isPresent()) {
            throw new ApplicationException(ErrorMessage.EMAIL_CONFLICT, "");
        }

        CompanyEntity company = resolveCompanyForRole(
                registerUserDto.companyId(),
                registerUserDto.role()
        );
        UserEntity newUser = new UserEntity();
        newUser.setCompany(company);
        newUser.setFullName(registerUserDto.fullName());
        newUser.setEmail(registerUserDto.email());
        newUser.setPasswordHash(passwordEncoder.encode(registerUserDto.password()));
        newUser.setRole(registerUserDto.role());
        newUser.setActive(false);

        this.userRepository.save(newUser);
    }

    @Override
    @Transactional
    public LoginResponseDTO loginUser(LoginUserDTO loginUserDTO) {

        UserEntity user = this.userRepository.findByEmail(loginUserDTO.email())
                .orElseThrow(() -> new ApplicationException(ErrorMessage.INVALID_CREDENTIALS, ""));

        boolean passwordMatch = passwordEncoder.matches(
                loginUserDTO.password(),
                user.getPasswordHash()
        );

        if (!passwordMatch) {
            throw new ApplicationException(ErrorMessage.INVALID_CREDENTIALS, "");
        }

        if (!user.getActive()) {
            throw new ApplicationException(ErrorMessage.USER_INACTIVE, "");
        }

        String accessToken = jwtGenerator.generateAccessToken(user);
        String refreshToken = refreshTokenService.createAndSaveRefreshToken(user);

        UserEntity userSaved = this.userRepository.save(user);

       return LoginResponseDTO.fromEntity(userSaved, accessToken, refreshToken);
    }

    @Override
    public UserResponseDTO createUser(CreateUserDTO createUserDTO) {

        assertCanManageRoleAndCompany(createUserDTO.companyId(), createUserDTO.role());

        if (userRepository.findByFullName(createUserDTO.fullName()).isPresent()) {
            throw new ApplicationException(ErrorMessage.USERNAME_CONFLICT, "");
        }

        if (userRepository.findByEmail(createUserDTO.email()).isPresent()) {
            throw new ApplicationException(ErrorMessage.EMAIL_CONFLICT, "");
        }

        CompanyEntity company = resolveCompanyForRole(
                createUserDTO.companyId(),
                createUserDTO.role()
        );

        UserEntity newUser = new UserEntity();
        newUser.setCompany(company);
        newUser.setFullName(createUserDTO.fullName());
        newUser.setEmail(createUserDTO.email());
        newUser.setPasswordHash(passwordEncoder.encode(createUserDTO.password()));
        newUser.setRole(createUserDTO.role());
        newUser.setActive(createUserDTO.isActive());

        UserEntity userSaved = this.userRepository.save(newUser);
        return UserResponseDTO.fromEntity(userSaved);
    }

    @Override
    public UserResponseDTO updateUser(UUID id, UpdateUserDTO updateUserDTO) {

        UserEntity findUser = this.findUserEntityById(id);
        assertUserAccess(findUser);

        if (updateUserDTO.role() != null) {
            assertCanManageRoleAndCompany(updateUserDTO.companyId(), updateUserDTO.role());
        } else if (updateUserDTO.companyId() != null) {
            currentUserService.assertCompanyAccess(updateUserDTO.companyId());
        }

        UserRole finalRole = updateUserDTO.role() != null ? updateUserDTO.role() : findUser.getRole();

        if (UserRole.SUPER_ADMIN.equals(finalRole)) {
            if (updateUserDTO.companyId() != null) {
                throw new ApplicationException(ErrorMessage.COMPANY_NOT_ALLOWED_FOR_SUPER_ADMIN, finalRole);
            }
            findUser.setCompany(null);
        } else {
            if (updateUserDTO.companyId() != null) {
                CompanyEntity company = findActiveCompanyOrThrow(updateUserDTO.companyId());
                findUser.setCompany(company);
            } else {
                if (findUser.getCompany() == null) {
                    throw new ApplicationException(ErrorMessage.COMPANY_REQUIRED_FOR_ROLE, finalRole);
                }
            }
        }

        if (updateUserDTO.fullName() != null && !updateUserDTO.fullName().equals(findUser.getFullName()) && userRepository.findByFullName(updateUserDTO.fullName()).isPresent()) {
            throw new ApplicationException(ErrorMessage.USERNAME_CONFLICT, updateUserDTO.fullName());
        }

        if (updateUserDTO.fullName() != null) {
            findUser.setFullName(updateUserDTO.fullName());
        }

        if (updateUserDTO.email() != null && !updateUserDTO.email().equals(findUser.getEmail()) && userRepository.findByEmail(updateUserDTO.email()).isPresent()) {
            throw new ApplicationException(ErrorMessage.EMAIL_CONFLICT, updateUserDTO.email());
        }

        if (updateUserDTO.email() != null) {
            findUser.setEmail(updateUserDTO.email());
        }

        if (updateUserDTO.password() != null) {
            findUser.setPasswordHash(passwordEncoder.encode(updateUserDTO.password()));
        }

        if (updateUserDTO.role() != null) {
            findUser.setRole(updateUserDTO.role());
        }

        if (updateUserDTO.isActive() != null) {
            findUser.setActive(updateUserDTO.isActive());
        }

        UserEntity userUpdated = this.userRepository.save(findUser);
        return UserResponseDTO.fromEntity(userUpdated);
    }

    @Override
    public PageResponse<UserResponseDTO> findAllUsers(int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("fullName").ascending());
        Page<UserEntity> result = userRepository.findAll(allowedUsersSpecification(), pageable);

        return toPageResponse(result);
    }

    @Override
    public PageResponse<UserResponseDTO> searchUsers(UserSearchParams params) {

        Specification<UserEntity> spec = Specification
                .where(UserSpecifications.hasSearchTerm(params.searchTerm()));

        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(UserSpecifications.belongsToCompany(companyFilter));
        }

        Sort sort = Sort.by(
                params.ascending() ? Sort.Direction.ASC : Sort.Direction.DESC,
                "fullName"
        );

        Pageable pageable = PageRequest.of(params.page(), params.size(), sort);
        Page<UserEntity> result = userRepository.findAll(spec, pageable);

        return toPageResponse(result);
    }

    @Override
    public UserResponseDTO findUserById(UUID id) {

        UserEntity findUserById = this.userRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.USER_NOT_FOUND_ID, "")
                );

        assertUserAccess(findUserById);

        return UserResponseDTO.fromEntity(findUserById);
    }

    @Override
    public UserEntity findUserByUsername(String username) {

        UserEntity user = this.userRepository.findByFullName(username)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.USER_NOT_FOUND_USERNAME, "")
                );

        assertUserAccess(user);
        return user;
    }

    @Override
    public UserResponseDTO findUserByEmail(String email) {

        UserEntity findUserByEmail = this.userRepository.findByEmail(email)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.USER_NOT_FOUND_EMAIL, "")
                );

        assertUserAccess(findUserByEmail);

        return UserResponseDTO.fromEntity(findUserByEmail);
    }


    @Override
    public void deleteUser(UUID id) {
        UserEntity user = this.findUserEntityById(id);
        assertUserAccess(user);
        userRepository.deleteById(user.getId());
    }

    @Override
    public UserEntity findUserEntityById(UUID id) {

        return this.userRepository.findById(id)
                .orElseThrow(() -> {
                    return new ApplicationException(ErrorMessage.USER_NOT_FOUND_ID, id);
                });
    }

    @Override
    public UserEntity findUserEntityByEmail(String email) {

        return this.userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    return new ApplicationException(ErrorMessage.USER_NOT_FOUND_EMAIL, email);
                });
    }

    private Specification<UserEntity> allowedUsersSpecification() {

        Specification<UserEntity> spec = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        UUID companyFilter = currentUserService.companyFilterForCurrentUser();

        if (companyFilter != null) {
            spec = spec.and(UserSpecifications.belongsToCompany(companyFilter));
        }

        return spec;
    }

    private PageResponse<UserResponseDTO> toPageResponse(Page<UserEntity> result) {

        return new PageResponse<>(
                result.getContent()
                        .stream()
                        .map(UserResponseDTO::fromEntity)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    private void assertUserAccess(UserEntity user) {

        if (currentUserService.isSuperAdmin()) {
            return;
        }

        UUID currentCompanyId = currentUserService.requireCurrentCompanyId();

        if (user.getCompany() == null || !currentCompanyId.equals(user.getCompany().getId())) {
            throw new ApplicationException(ErrorMessage.ACCESS_DENIED, user.getId());
        }
    }

    private void assertCanManageRoleAndCompany(UUID requestedCompanyId, UserRole role) {

        if (currentUserService.isSuperAdmin()) {
            return;
        }

        if (UserRole.SUPER_ADMIN.equals(role)) {
            throw new ApplicationException(ErrorMessage.ACCESS_DENIED, role);
        }

        if (requestedCompanyId != null) {
            currentUserService.assertCompanyAccess(requestedCompanyId);
        }
    }

    private CompanyEntity resolveCompanyForRole(UUID companyId, UserRole role) {
        if (UserRole.SUPER_ADMIN.equals(role)) {
            if (companyId != null) {
                throw new ApplicationException(ErrorMessage.COMPANY_NOT_ALLOWED_FOR_SUPER_ADMIN, role);
            }
            return null;
        }

        if (companyId == null) {
            throw new ApplicationException(ErrorMessage.COMPANY_REQUIRED_FOR_ROLE, role);
        }

        return findActiveCompanyOrThrow(companyId);
    }

    private CompanyEntity findActiveCompanyOrThrow(UUID companyId) {

        CompanyEntity company = this.companyRepository.findById(companyId)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.COMPANY_NOT_FOUND_ID, companyId));

        if (!CompanyStatus.ACTIVE.equals(company.getStatus())) {
            throw new ApplicationException(ErrorMessage.COMPANY_INACTIVE, companyId);
        }
        return company;
    }

}
