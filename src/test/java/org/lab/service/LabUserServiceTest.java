package org.lab.service;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.lab.dto.AuthResponseDto;
import org.lab.dto.LabUserCreateDto;
import org.lab.dto.LabUserReadDto;
import org.lab.exception.BadRequestException;
import org.lab.mapping.LabUserToLabUserReadDtoMapper;
import org.lab.model.LabUser;
import org.lab.repository.LabUserRepository;
import org.lab.util.JwtUtil;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LabUserServiceTest {

    @Mock
    private LabUserRepository labUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private LabUserToLabUserReadDtoMapper mapper;

    @InjectMocks
    private LabUserService service;

    private UUID userId;
    private String username;
    private String password;
    private String encodedPassword;
    private LabUser user;
    private LabUser savedUser;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        username = "testuser";
        password = "password123";
        encodedPassword = "encodedPassword123";

        user = new LabUser();
        user.setId(userId);
        user.setUsername(username);
        user.setPasswordHash(encodedPassword);

        savedUser = new LabUser();
        savedUser.setId(userId);
        savedUser.setUsername(username);
        savedUser.setPasswordHash(encodedPassword);
    }

    @Test
    @DisplayName("Создание пользователя - успех")
    void create_thenSuccess() throws BadRequestException {
        LabUserCreateDto createDto = new LabUserCreateDto(username, password);
        LabUserReadDto expectedDto = new LabUserReadDto(userId, username);

        when(labUserRepository.existsByUsername(username)).thenReturn(false);
        when(passwordEncoder.encode(password)).thenReturn(encodedPassword);
        when(labUserRepository.save(any(LabUser.class))).thenReturn(savedUser);
        when(mapper.map(savedUser)).thenReturn(expectedDto);

        LabUserReadDto result = service.create(createDto);

        assertNotNull(result);
        assertEquals(userId, result.id());
        assertEquals(username, result.username());

        verify(labUserRepository).existsByUsername(username);
        verify(passwordEncoder).encode(password);
        verify(labUserRepository).save(any(LabUser.class));
        verify(mapper).map(savedUser);
    }

    @Test
    @DisplayName("Создание пользователя - ошибка если пользователь уже существует")
    void create_whenUserExists_thenThrowException() {
        LabUserCreateDto createDto = new LabUserCreateDto(username, password);
        when(labUserRepository.existsByUsername(username)).thenReturn(true);

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> service.create(createDto));

        assertTrue(exception.getMessage().contains("already exists"));

        verify(labUserRepository).existsByUsername(username);
        verify(passwordEncoder, never()).encode(any());
        verify(labUserRepository, never()).save(any());
        verify(mapper, never()).map(any());
    }

    @Test
    @DisplayName("Логин - успех")
    void login_thenSuccess() {
        LabUserCreateDto loginDto = new LabUserCreateDto(username, password);
        String token = "jwt-token-123";

        when(labUserRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(password, encodedPassword)).thenReturn(true);
        when(jwtUtil.generateToken(userId, username)).thenReturn(token);

        AuthResponseDto result = service.login(loginDto);

        assertNotNull(result);
        assertEquals(token, result.token());

        verify(labUserRepository).findByUsername(username);
        verify(passwordEncoder).matches(password, encodedPassword);
        verify(jwtUtil).generateToken(userId, username);
    }

    @Test
    @DisplayName("Логин - ошибка если пользователь не найден")
    void login_whenUserNotFound_thenThrowException() {
        LabUserCreateDto loginDto = new LabUserCreateDto(username, password);
        when(labUserRepository.findByUsername(username)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> service.login(loginDto));

        assertTrue(exception.getMessage().contains("not found"));

        verify(labUserRepository).findByUsername(username);
        verify(passwordEncoder, never()).matches(any(), any());
        verify(jwtUtil, never()).generateToken(any(), any());
    }

    @Test
    @DisplayName("Логин - ошибка если пароль неверный")
    void login_whenInvalidPassword_thenThrowException() {
        LabUserCreateDto loginDto = new LabUserCreateDto(username, "wrongpassword");
        when(labUserRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpassword", encodedPassword)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.login(loginDto));

        assertEquals("Invalid password", exception.getMessage());

        verify(labUserRepository).findByUsername(username);
        verify(passwordEncoder).matches("wrongpassword", encodedPassword);
        verify(jwtUtil, never()).generateToken(any(), any());
    }
}