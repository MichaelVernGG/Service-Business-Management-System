package com.michael.sbms.config;

import com.michael.sbms.model.Admin;
import com.michael.sbms.repository.AdminRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Configuration
public class AdminPasswordMigration {

    @Bean
    ApplicationRunner migrateLegacyAdminPasswords(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {

        return args -> migrate(adminRepository, passwordEncoder);
    }

    @Transactional
    protected void migrate(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        for (Admin admin : adminRepository.findAll()) {
            String storedPassword = admin.getPassword();
            if (storedPassword != null && !isBcryptHash(storedPassword)) {
                admin.setPassword(passwordEncoder.encode(storedPassword));
                adminRepository.save(admin);
            }
        }
    }

    private boolean isBcryptHash(String value) {
        return value.matches("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");
    }
}
