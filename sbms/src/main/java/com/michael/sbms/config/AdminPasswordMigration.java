package com.michael.sbms.config;

import com.michael.sbms.service.AdminPasswordMigrationService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminPasswordMigration {

    @Bean
    ApplicationRunner migrateLegacyAdminPasswords(
            AdminPasswordMigrationService migrationService) {
        return args -> migrationService.migrateLegacyPasswords();
    }
}
