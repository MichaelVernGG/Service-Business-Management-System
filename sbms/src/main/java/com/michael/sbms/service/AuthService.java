package com.michael.sbms.service;

import com.michael.sbms.model.Admin;
import com.michael.sbms.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Admin createAdmin(String username, String rawPassword) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (rawPassword == null || rawPassword.length() < 12) {
            throw new IllegalArgumentException("Administrator passwords must be at least 12 characters long.");
        }
        if (adminRepository.findByUsername(username.trim()).isPresent()) {
            throw new IllegalArgumentException("An administrator with that username already exists.");
        }

        Admin admin = new Admin(username.trim(), passwordEncoder.encode(rawPassword));
        return adminRepository.save(admin);
    }
}
