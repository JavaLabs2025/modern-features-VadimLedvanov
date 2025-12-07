package org.lab.controller;

import lombok.RequiredArgsConstructor;
import org.lab.dto.AuthResponseDto;
import org.lab.dto.LabUserCreateDto;
import org.lab.dto.LabUserReadDto;
import org.lab.exception.BadRequestException;
import org.lab.service.LabUserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Контроллер для работы с пользователями
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final LabUserService service;

    @PostMapping("/register")
    public LabUserReadDto register(@RequestBody LabUserCreateDto dto) throws BadRequestException {
        return service.create(dto);
    }

    @PostMapping("/login")
    public AuthResponseDto login(@RequestBody LabUserCreateDto dto) {
        return service.login(dto);
    }
}
