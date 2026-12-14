package com.michael.sbms.service;

import com.michael.sbms.model.Admin;
import com.michael.sbms.repository.AdminRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AdminRepository adminRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void createAdminStoresEncodedPassword() {
        AuthService service = new AuthService(adminRepository, passwordEncoder);
        when(adminRepository.findByUsername("owner")).thenReturn(Optional.empty());
        when(adminRepository.save(any(Admin.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Admin saved = service.createAdmin("owner", "a-strong-password");

        assertNotEquals("a-strong-password", saved.getPassword());
        assertTrue(passwordEncoder.matches("a-strong-password", saved.getPassword()));
        verify(adminRepository).save(any(Admin.class));
    }

    @Test
    void createAdminRejectsShortPassword() {
        AuthService service = new AuthService(adminRepository, passwordEncoder);

        assertThrows(IllegalArgumentException.class, () -> service.createAdmin("owner", "short"));
        verifyNoInteractions(adminRepository);
    }

    @Test
    void createAdminRejectsDuplicateUsername() {
        AuthService service = new AuthService(adminRepository, passwordEncoder);
        when(adminRepository.findByUsername("owner"))
            .thenReturn(Optional.of(new Admin("owner", "existing-hash")));

        assertThrows(IllegalArgumentException.class,
            () -> service.createAdmin("owner", "a-strong-password"));
        verify(adminRepository, never()).save(any(Admin.class));
    }
}
