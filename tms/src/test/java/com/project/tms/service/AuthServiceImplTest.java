package com.project.tms.service;

import com.project.tms.entity.UserEntity;
import com.project.tms.exception.UsernameAlreadyExistsException;
import com.project.tms.repository.UserRepository;
import com.project.tms.request.RegisterRequest;
import com.project.tms.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceImplTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthServiceImpl(mock(AuthenticationManager.class), mock(JwtUtil.class),
                userRepository, passwordEncoder);
    }

    private static RegisterRequest request(String username, String password) {
        RegisterRequest request = new RegisterRequest();
        request.setUsername(username);
        request.setPassword(password);
        return request;
    }

    @Test
    void registerSavesHashedPasswordAndUserRole() {
        when(userRepository.findByUsername("bob")).thenReturn(Optional.empty());

        authService.register(request("bob", "longenough"));

        ArgumentCaptor<UserEntity> saved = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).saveAndFlush(saved.capture());
        assertEquals("bob", saved.getValue().getUsername());
        assertEquals("USER", saved.getValue().getRole());
        assertNotEquals("longenough", saved.getValue().getPassword());
        assertTrue(passwordEncoder.matches("longenough", saved.getValue().getPassword()));
    }

    @Test
    void registerRefusesExistingUsername() {
        when(userRepository.findByUsername("bob")).thenReturn(Optional.of(new UserEntity()));

        assertThrows(UsernameAlreadyExistsException.class, () -> authService.register(request("bob", "longenough")));
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void registerTurnsUniqueConstraintRaceIntoConflict() {
        when(userRepository.findByUsername("bob")).thenReturn(Optional.empty());
        when(userRepository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("duplicate key"));

        assertThrows(UsernameAlreadyExistsException.class, () -> authService.register(request("bob", "longenough")));
    }

    @Test
    void registerRefusesPasswordOver72Bytes() {
        // 40 characters, but 80 bytes in UTF-8
        String password = "é".repeat(40);

        assertThrows(IllegalArgumentException.class, () -> authService.register(request("bob", password)));
        verify(userRepository, never()).saveAndFlush(any());
    }
}
