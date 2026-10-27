package com.nexo_chain.shared.security;

import com.nexo_chain.modules.auth.providers.CustomUserDetails;
import com.nexo_chain.modules.users.enums.UserRole;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.UUID;

@Service
public class CurrentUserService {

    public Authentication getAuthentication() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof CustomUserDetails)) {
            throw new ApplicationException(ErrorMessage.UNAUTHORIZED, "");
        }

        return authentication;
    }

    public CustomUserDetails getCurrentUserDetails() {
        return (CustomUserDetails) getAuthentication().getPrincipal();
    }

    public UUID getCurrentUserId() {
        return getCurrentUserDetails().getId();
    }

    public UUID getCurrentUserIdOrNull() {
        try {
            return getCurrentUserId();
        } catch (RuntimeException ex) {
            return null;
        }
    }

    public UUID getCurrentCompanyIdOrNull() {
        try {
            return getCurrentCompanyId();
        } catch (RuntimeException ex) {
            return null;
        }
    }

    public UserRole getCurrentRole() {

        String authority = getCurrentUserDetails()
                .getAuthorities()
                .stream()
                .findFirst()
                .orElseThrow(() -> new ApplicationException(ErrorMessage.UNAUTHORIZED, "Authenticated user has no role"))
                .getAuthority();

        return UserRole.valueOf(authority.replace("ROLE_", ""));
    }

    public boolean isSuperAdmin() {
        return UserRole.SUPER_ADMIN.equals(getCurrentRole());
    }

    public UUID getCurrentCompanyId() {
        return getCurrentUserDetails().getCompanyId();
    }

    public UUID requireCurrentCompanyId() {

        UUID companyId = getCurrentCompanyId();

        if (companyId == null) {
            throw new ApplicationException(ErrorMessage.COMPANY_REQUIRED_FOR_ROLE, getCurrentRole());
        }

        return companyId;
    }

    public void assertCompanyAccess(UUID companyId) {

        if (isSuperAdmin()) {
            return;
        }

        if (companyId == null || !Objects.equals(companyId, requireCurrentCompanyId())) {
            throw new ApplicationException(ErrorMessage.ACCESS_DENIED, companyId);
        }
    }

    public UUID resolveCompanyId(UUID requestedCompanyId) {

        if (isSuperAdmin()) {
            if (requestedCompanyId == null) {
                throw new ApplicationException(ErrorMessage.COMPANY_ID_REQUIRED, "SUPER_ADMIN");
            }
            return requestedCompanyId;
        }

        UUID currentCompanyId = requireCurrentCompanyId();

        if (requestedCompanyId != null && !requestedCompanyId.equals(currentCompanyId)) {
            throw new ApplicationException(ErrorMessage.ACCESS_DENIED, requestedCompanyId);
        }

        return currentCompanyId;
    }

    public UUID companyFilterForCurrentUser() {
        return isSuperAdmin() ? null : requireCurrentCompanyId();
    }
}
