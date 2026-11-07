package com.nexo_chain.modules.users.service;

import com.nexo_chain.modules.seed.service.AdminSeedService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SuperAdminBootstrapService {

    private final AdminSeedService adminSeedService;
    private final boolean enabled;

    public SuperAdminBootstrapService(
            AdminSeedService adminSeedService,
            @Value("${app.bootstrap.super-admin.enabled:true}") boolean enabled
    ) {
        this.adminSeedService = adminSeedService;
        this.enabled = enabled;
    }

    public void bootstrap() {
        if (enabled) {
            adminSeedService.ensureSuperAdmin();
        }
    }
}
