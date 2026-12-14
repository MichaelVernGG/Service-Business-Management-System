package com.michael.sbms.service;

import com.michael.sbms.model.Admin;
import com.michael.sbms.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminPasswordMigrationService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminPasswordMigrationService(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public int migrateLegacyPasswords() {
        int migratedCount = 0;

        for (Admin admin : adminRepository.findAll()) {
            String storedPassword = admin.getPassword();
            if (storedPassword != null && !isBcryptHash(storedPassword)) {
                admin.setPassword(passwordEncoder.encode(storedPassword));
                migratedCount++;
            }
        }

        if (migratedCount > 0) {
            adminRepository.flush();
        }

        return migratedCount;
    }

    private boolean isBcryptHash(String value) {
        return value.matches("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");
    }
}
