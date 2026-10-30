package com.nexo_chain.modules.users.service;

import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.modules.users.enums.UserRole;
import com.nexo_chain.modules.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SuperAdminBootstrapService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;
    private final String fullName;
    private final String email;
    private final String password;

    public SuperAdminBootstrapService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.super-admin.enabled:true}") boolean enabled,
            @Value("${app.bootstrap.super-admin.full-name:Super Admin}") String fullName,
            @Value("${app.bootstrap.super-admin.email:superadmin@nexochain.local}") String email,
            @Value("${app.bootstrap.super-admin.password:Password1!}") String password
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
    }

    @Transactional
    public void bootstrap() {
        if (!enabled) {
            return;
        }

        UserEntity user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            user = userRepository.findByFullName(fullName).orElse(null);
            if (user != null) {
                user.setEmail(email);
            }
        }

        if (user == null) {
            user = new UserEntity();
            user.setCompany(null);
            user.setFullName(fullName);
            user.setEmail(email);
            user.setRole(UserRole.SUPER_ADMIN);
        }

        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(UserRole.SUPER_ADMIN);
        user.setActive(true);
        user.setImageFileName(null);

        userRepository.save(user);
    }
}
