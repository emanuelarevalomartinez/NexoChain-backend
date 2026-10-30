package com.nexo_chain.modules.users.bootstrap;

import com.nexo_chain.modules.users.service.SuperAdminBootstrapService;
import lombok.AllArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class SuperAdminBootstrapRunner implements ApplicationRunner {

    private final SuperAdminBootstrapService superAdminBootstrapService;

    @Override
    public void run(ApplicationArguments args) {
        superAdminBootstrapService.bootstrap();
    }
}
