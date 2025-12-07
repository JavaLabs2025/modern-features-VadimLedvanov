package org.lab.controller;

import lombok.RequiredArgsConstructor;
import org.lab.dto.*;
import org.lab.service.BugReportService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Контроллер для работы с ошибками
 */
@RestController
@RequestMapping("/bug-reports")
@RequiredArgsConstructor
public class BugReportController {

    private final BugReportService service;

    @GetMapping
    public List<BugReportReadDto> getBugReportsByUserId(@RequestParam("userId") UUID userId) {
        return service.getBugReportsByUserId(userId);
    }

    @GetMapping("/all")
    public List<BugReportReadDto> getAll(@RequestParam("projectId") UUID projectId) {
        return service.getAll(projectId);
    }

    @PostMapping
    public BugReportReadDto create(@RequestBody BugReportCreateDto createDto) {
        return service.create(createDto);
    }

    @GetMapping("/{id}")
    public BugReportReadDto getById(@PathVariable("id") UUID id) {
        return service.getById(id);
    }

    @PatchMapping("/{id}")
    public BugReportReadDto updateStatus(@PathVariable("id") UUID id,
                                         @RequestBody UpdateBugReportStatusDto dto,
                                         @AuthenticationPrincipal UserPrincipal principal) {
        return service.updateStatus(id, dto, principal);
    }

    @GetMapping("/test")
    public BugReportMessageDto testProject(@RequestParam("projectId") UUID projectId,
                                           @AuthenticationPrincipal UserPrincipal principal) {
        return service.testProject(projectId, principal);
    }
}
