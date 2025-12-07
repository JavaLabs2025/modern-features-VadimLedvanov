package org.lab.controller;

import lombok.RequiredArgsConstructor;
import org.lab.dto.*;
import org.lab.service.ProjectService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Контроллер для работы с проектами
 */
@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService service;

    @GetMapping
    public List<CodeNameDto> getProjectsByUserId(@RequestParam("userId") UUID userId) {
        return service.getProjectsByUserId(userId);
    }

    @PostMapping
    public ProjectReadDto create(@RequestBody ProjectCreateDto createDto) {
        return service.create(createDto);
    }

    @GetMapping("/{id}")
    public ProjectReadDto get(@PathVariable("id") UUID id) {
        return service.getById(id);
    }

    @PatchMapping("/{id}/members")
    public void addUserToProject(@PathVariable("id") UUID id,
                                 @AuthenticationPrincipal UserPrincipal principal,
                                 @RequestBody AddUserToProjectDto dto) {
        service.addUserToProject(id, dto, principal);
    }
}
