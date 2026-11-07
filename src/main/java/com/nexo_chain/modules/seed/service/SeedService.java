package com.nexo_chain.modules.seed.service;

import com.nexo_chain.modules.seed.dto.SeedCleanupResultDTO;
import com.nexo_chain.modules.seed.dto.SeedResultDTO;
import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.modules.users.repository.UserRepository;
import com.nexo_chain.shared.exceptions.ApplicationException;
import com.nexo_chain.shared.exceptions.ErrorMessage;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class SeedService {

    private final DatabaseCleanupService databaseCleanupService;
    private final DemoDataSeeder demoDataSeeder;
    private final AdminSeedService adminSeedService;
    private final UserRepository userRepository;

    public SeedService(
            DatabaseCleanupService databaseCleanupService,
            DemoDataSeeder demoDataSeeder,
            AdminSeedService adminSeedService,
            UserRepository userRepository
    ) {
        this.databaseCleanupService = databaseCleanupService;
        this.demoDataSeeder = demoDataSeeder;
        this.adminSeedService = adminSeedService;
        this.userRepository = userRepository;
    }

    @Transactional
    public SeedResultDTO clearAll() {
        databaseCleanupService.clearAll();

        return new SeedResultDTO(
                "CLEAR",
                true,
                null,
                Map.of(),
                LocalDateTime.now()
        );
    }

    @Transactional
    public SeedCleanupResultDTO clearAllExceptAdmin() {
        String adminEmail = adminSeedService.getEmail();

        UserEntity admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ApplicationException(ErrorMessage.USER_NOT_FOUND_EMAIL, adminEmail));

        databaseCleanupService.clearAllExceptUser(admin.getId());

        return new SeedCleanupResultDTO(
                "CLEAR_KEEP_ADMIN",
                true,
                true,
                adminEmail,
                LocalDateTime.now()
        );
    }

    @Transactional
    public SeedResultDTO seedDemo(boolean reset) {
        if (reset) {
            databaseCleanupService.clearAll();
        }

        SeedResultDTO result = demoDataSeeder.seedDemoData(adminSeedService.getEmail(), reset);
        adminSeedService.ensureSuperAdmin();

        return result;
    }

    @Transactional
    public SeedResultDTO seedAdmin(Authentication authentication) {
        boolean authenticatedSuperAdmin = authentication != null
                && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_SUPER_ADMIN".equals(authority.getAuthority()));

        if (!authenticatedSuperAdmin && userRepository.count() > 0) {
            throw new ApplicationException(ErrorMessage.ACCESS_DENIED, java.util.Map.of());
        }

        UserEntity admin = adminSeedService.ensureSuperAdmin();

        return new SeedResultDTO(
                "ADMIN",
                false,
                admin.getEmail(),
                Map.of("superAdmins", 1),
                LocalDateTime.now()
        );
    }
}
