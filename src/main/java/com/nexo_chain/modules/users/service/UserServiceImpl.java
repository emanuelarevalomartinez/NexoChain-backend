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
import com.nexo_chain.modules.audit_logs.repository.AuditLogRepository;
import com.nexo_chain.modules.audit_logs.service.AuditLogService;
import com.nexo_chain.modules.users.repository.UserRepository;
import com.nexo_chain.modules.users.repository.specifications.UserSpecifications;
import com.nexo_chain.shared.files.ImageFolder;
import com.nexo_chain.shared.files.ImageStorageService;
import com.nexo_chain.shared.response.PageResponse;
import com.nexo_chain.shared.security.CurrentUserService;
import com.nexo_chain.shared.security.LoginAttemptService;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

import java.util.LinkedHashMap;
import java.util.Map;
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
    private final AuditLogService auditLogService;
    private final AuditLogRepository auditLogRepository;
    private final ImageStorageService imageStorageService;
    private final LoginAttemptService loginAttemptService;

    @Override
    @Transactional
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

        UserEntity userSaved = this.userRepository.save(newUser);

        auditLogService.record(
                "AUTH_USER_REGISTERED",
                "USER",
                userSaved.getId(),
                userSaved.getCompany() != null ? userSaved.getCompany().getId() : null,
                null,
                Map.of(
                        "email", userSaved.getEmail(),
                        "role", userSaved.getRole().name(),
                        "active", userSaved.getActive()
                )
        );
    }

    @Override
    @Transactional
    public LoginResponseDTO loginUser(LoginUserDTO loginUserDTO) {

        String clientIp = resolveClientIp();

        loginAttemptService.checkAllowed(loginUserDTO.email(), clientIp);

        UserEntity user = this.userRepository.findByEmail(loginUserDTO.email()).orElse(null);

        if (user == null) {
            loginAttemptService.recordFailure(loginUserDTO.email(), clientIp);
            auditLogService.recordFailure(
                    "AUTH_LOGIN_FAILED",
                    "AUTH",
                    null,
                    null,
                    null,
                    Map.of("email", loginUserDTO.email(), "reason", "INVALID_CREDENTIALS")
            );
            throw new ApplicationException(ErrorMessage.INVALID_CREDENTIALS, "");
        }

        boolean passwordMatch = passwordEncoder.matches(
                loginUserDTO.password(),
                user.getPasswordHash()
        );

        if (!passwordMatch) {
            loginAttemptService.recordFailure(loginUserDTO.email(), clientIp);
            auditLogService.recordFailure(
                    "AUTH_LOGIN_FAILED",
                    "AUTH",
                    user.getId(),
                    user.getCompany() != null ? user.getCompany().getId() : null,
                    user.getId(),
                    Map.of("email", loginUserDTO.email(), "reason", "INVALID_CREDENTIALS")
            );
            throw new ApplicationException(ErrorMessage.INVALID_CREDENTIALS, "");
        }

        if (!user.getActive()) {
            loginAttemptService.recordFailure(loginUserDTO.email(), clientIp);
            auditLogService.recordFailure(
                    "AUTH_LOGIN_FAILED",
                    "AUTH",
                    user.getId(),
                    user.getCompany() != null ? user.getCompany().getId() : null,
                    user.getId(),
                    Map.of("email", loginUserDTO.email(), "reason", "USER_INACTIVE")
            );
            throw new ApplicationException(ErrorMessage.USER_INACTIVE, "");
        }

        String accessToken = jwtGenerator.generateAccessToken(user);
        String refreshToken = refreshTokenService.createAndSaveRefreshToken(user);

        UserEntity userSaved = this.userRepository.save(user);

        loginAttemptService.recordSuccess(loginUserDTO.email(), clientIp);

        auditLogService.record(
                "AUTH_LOGIN_SUCCESS",
                "AUTH",
                userSaved.getId(),
                userSaved.getCompany() != null ? userSaved.getCompany().getId() : null,
                userSaved.getId(),
                Map.of("email", userSaved.getEmail(), "role", userSaved.getRole().name())
        );

       return LoginResponseDTO.fromEntity(userSaved, accessToken, refreshToken);
    }

    @Override
    @Transactional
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

        auditLogService.record(
                "USER_CREATED",
                "USER",
                userSaved.getId(),
                userSaved.getCompany() != null ? userSaved.getCompany().getId() : null,
                currentUserService.getCurrentUserId(),
                Map.of(
                        "email", userSaved.getEmail(),
                        "role", userSaved.getRole().name(),
                        "active", userSaved.getActive()
                )
        );

        return UserResponseDTO.fromEntity(userSaved);
    }

    @Override
    @Transactional
    public UserResponseDTO updateUser(UUID id, UpdateUserDTO updateUserDTO) {

        UserEntity findUser = this.findUserEntityById(id);
        assertUserAccess(findUser);

        UUID previousCompanyId = findUser.getCompany() != null ? findUser.getCompany().getId() : null;
        String previousFullName = findUser.getFullName();
        String previousEmail = findUser.getEmail();
        UserRole previousRole = findUser.getRole();
        Boolean previousActive = findUser.getActive();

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

        auditLogService.record(
                "USER_UPDATED",
                "USER",
                userUpdated.getId(),
                userUpdated.getCompany() != null ? userUpdated.getCompany().getId() : null,
                currentUserService.getCurrentUserId(),
                new LinkedHashMap<>() {{
                    put("previousFullName", previousFullName);
                    put("fullName", userUpdated.getFullName());
                    put("previousEmail", previousEmail);
                    put("email", userUpdated.getEmail());
                    put("previousRole", previousRole.name());
                    put("role", userUpdated.getRole().name());
                    put("previousActive", previousActive);
                    put("active", userUpdated.getActive());
                    put("previousCompanyId", String.valueOf(previousCompanyId));
                    put("companyId", String.valueOf(userUpdated.getCompany() != null ? userUpdated.getCompany().getId() : null));
                }}
        );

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
    @Transactional
    public void deleteUser(UUID id) {
        UserEntity user = this.findUserEntityById(id);
        assertUserAccess(user);

        UUID companyId = user.getCompany() != null ? user.getCompany().getId() : null;
        String fullName = user.getFullName();
        String email = user.getEmail();
        UUID actorUserId = currentUserService.getCurrentUserIdOrNull();
        UUID actorCompanyId = currentUserService.getCurrentCompanyIdOrNull();

        auditLogRepository.detachUser(id);

        try {
            userRepository.deleteById(user.getId());
            userRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ApplicationException(ErrorMessage.USER_HAS_DEPENDENCIES, id);
        }

        auditLogService.record(
                "USER_DELETED",
                "USER",
                id,
                companyId,
                null,
                Map.of(
                        "fullName", fullName,
                        "email", email,
                        "actorUserId", String.valueOf(actorUserId),
                        "actorCompanyId", String.valueOf(actorCompanyId)
                )
        );
    }

    @Override
    @Transactional
    public UserResponseDTO uploadUserImage(UUID id, MultipartFile file) {

        UserEntity user = findUserEntityById(id);

        UUID actorUserId = null;
        boolean authenticated = false;
        try {
            actorUserId = currentUserService.getCurrentUserId();
            authenticated = true;
        } catch (RuntimeException ignored) {
        }

        if (authenticated) {
            assertUserAccess(user);
        } else if (Boolean.TRUE.equals(user.getActive())) {
            throw new ApplicationException(ErrorMessage.UNAUTHORIZED, id);
        }

        String oldFileName = user.getImageFileName();
        String newFileName = imageStorageService.storeImage(file, ImageFolder.USERS);

        user.setImageFileName(newFileName);
        UserEntity saved = userRepository.save(user);

        if (oldFileName != null) {
            imageStorageService.deleteImage(oldFileName, ImageFolder.USERS);
        }

        auditLogService.record(
                "USER_IMAGE_UPLOADED",
                "USER",
                saved.getId(),
                saved.getCompany() != null ? saved.getCompany().getId() : null,
                actorUserId,
                Map.of("imageFileName", newFileName)
        );

        return UserResponseDTO.fromEntity(saved);
    }

    @Override
    @Transactional
    public UserResponseDTO deleteUserImage(UUID id) {

        UserEntity user = findUserEntityById(id);
        assertUserAccess(user);

        if (user.getImageFileName() == null) {
            throw new ApplicationException(ErrorMessage.IMAGE_NOT_FOUND, id);
        }

        String oldFileName = user.getImageFileName();
        imageStorageService.deleteImage(oldFileName, ImageFolder.USERS);
        user.setImageFileName(null);

        UserEntity saved = userRepository.save(user);

        auditLogService.record(
                "USER_IMAGE_DELETED",
                "USER",
                saved.getId(),
                saved.getCompany() != null ? saved.getCompany().getId() : null,
                currentUserService.getCurrentUserId(),
                Map.of("imageFileName", oldFileName)
        );

        return UserResponseDTO.fromEntity(saved);
    }

    @Override
    public Resource loadUserImage(UUID id) {

        UserEntity user = findUserEntityById(id);

        if (user.getImageFileName() == null) {
            throw new ApplicationException(ErrorMessage.IMAGE_NOT_FOUND, id);
        }

        return imageStorageService.loadImage(user.getImageFileName(), ImageFolder.USERS);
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

    private String resolveClientIp() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return "unknown";
            }
            HttpServletRequest request = attributes.getRequest();
            String forwarded = request.getHeader("X-Forwarded-For");
            if (forwarded != null && !forwarded.isBlank()) {
                return forwarded.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        } catch (Exception ex) {
            return "unknown";
        }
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
