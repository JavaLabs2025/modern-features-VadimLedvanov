package org.lab.controller;

import lombok.RequiredArgsConstructor;
import org.lab.dto.MilestoneCreateDto;
import org.lab.dto.MilestoneReadDto;
import org.lab.dto.MilestoneUpdateStatusDto;
import org.lab.service.MilestoneService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Контроллер для работы с мейлстоунами
 */
@RestController
@RequestMapping("/milestones")
@RequiredArgsConstructor
public class MilestoneController {

    private final MilestoneService service;

    @PostMapping
    public MilestoneReadDto create(@RequestBody MilestoneCreateDto createDto) {
        return service.create(createDto);
    }

    @GetMapping("/{id}")
    public MilestoneReadDto getById(@PathVariable("id") UUID id) {
        return service.getById(id);
    }

    @PatchMapping("/{id}")
    public MilestoneReadDto updateStatus(@PathVariable("id") UUID id,
                                         @RequestBody MilestoneUpdateStatusDto updateDto) {
        return service.updateStatus(id, updateDto);
    }
}
