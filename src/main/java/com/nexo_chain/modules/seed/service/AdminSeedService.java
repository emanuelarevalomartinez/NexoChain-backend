package com.nexo_chain.modules.seed.service;

import com.nexo_chain.modules.users.entity.UserEntity;
import com.nexo_chain.modules.users.enums.UserRole;
import com.nexo_chain.modules.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminSeedService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String fullName;
    private final String email;
    private final String password;

    public AdminSeedService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.super-admin.full-name:pepe}") String fullName,
            @Value("${app.bootstrap.super-admin.email:pepe@gmail.com}") String email,
            @Value("${app.bootstrap.super-admin.password:passwordS5*}") String password
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
    }

    @Transactional
    public UserEntity ensureSuperAdmin() {
        UserEntity user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            user = userRepository.findByFullName(fullName).orElse(null);
        }

        if (user == null) {
            user = new UserEntity();
        }

        user.setCompany(null);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(UserRole.SUPER_ADMIN);
        user.setActive(true);
        user.setImageFileName(null);

        return userRepository.save(user);
    }

    public String getEmail() {
        return email;
    }
}
