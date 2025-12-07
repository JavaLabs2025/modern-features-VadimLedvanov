package org.lab.service;

import jakarta.persistence.EntityNotFoundException;
import org.lab.exception.BadRequestException;
import org.springframework.transaction.annotation.Transactional;
import org.lab.base.service.BaseService;
import org.lab.dto.AuthResponseDto;
import org.lab.dto.LabUserCreateDto;
import org.lab.dto.LabUserReadDto;
import org.lab.mapping.LabUserToLabUserReadDtoMapper;
import org.lab.model.LabUser;
import org.lab.repository.LabUserRepository;
import org.lab.util.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LabUserService extends BaseService<LabUser, LabUserCreateDto, LabUserReadDto> {
    private final LabUserRepository labUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final LabUserToLabUserReadDtoMapper mapper;

    protected LabUserService(LabUserRepository repository,
                             LabUserRepository labUserRepository,
                             PasswordEncoder passwordEncoder,
                             JwtUtil jwtUtil, LabUserToLabUserReadDtoMapper mapper) {
        super(repository);
        this.labUserRepository = labUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.mapper = mapper;
    }

    /**
     * Создает уникального пользователя в системе
     * @param createDto Принимает логин и пароль
     * @return Возвращает ДТО пользователя
     */
    @Override
    public LabUserReadDto create(LabUserCreateDto createDto) throws BadRequestException {
        if (labUserRepository.existsByUsername(createDto.username())) {
            throw new BadRequestException(STR."User with username: \{createDto.username()} already exists.");
        }

        LabUser newUser = new LabUser();
        newUser.setUsername(createDto.username());
        newUser.setPasswordHash(passwordEncoder.encode(createDto.password()));

        return mapper.map(labUserRepository.save(newUser));
    }

    /**
     * Авторизация в систему
     * @param dto Принимает логин и пароль
     * @return Возврашает JWT token строку
     */
    @Transactional(readOnly = true)
    public AuthResponseDto login(LabUserCreateDto dto) {
        LabUser user = labUserRepository.findByUsername(dto.username())
                .orElseThrow(() -> new EntityNotFoundException(STR."User with username: \{dto.username()} not found."));

        if (!passwordEncoder.matches(dto.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid password");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        return new AuthResponseDto(token);
    }
}
