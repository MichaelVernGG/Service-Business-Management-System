package com.michael.sbms.config;

import com.michael.sbms.repository.AdminRepository;
import com.michael.sbms.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminBootstrap {

    @Bean
    ApplicationRunner createInitialAdmin(
            AuthService authService,
            AdminRepository adminRepository,
            @Value("${app.admin.username:}") String username,
            @Value("${app.admin.password:}") String password) {

        return args -> {
            if (username.isBlank() && password.isBlank()) {
                return;
            }
            if (username.isBlank() || password.isBlank()) {
                throw new IllegalStateException(
                    "Set both APP_ADMIN_USERNAME and APP_ADMIN_PASSWORD to provision the initial administrator.");
            }
            if (adminRepository.findByUsername(username.trim()).isEmpty()) {
                authService.createAdmin(username, password);
            }
        };
    }
}
