package org.lab.controller;

import lombok.RequiredArgsConstructor;
import org.lab.dto.*;
import org.lab.service.TicketService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Контроллер для работы с заданиями
 */
@RestController
@RequestMapping("/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService service;

    @GetMapping
    public List<TicketReadDto> getTicketByUserId(@RequestParam("userId") UUID userId) {
        return service.getTicketsByUserId(userId);
    }

    @PostMapping
    public TicketReadDto create(@RequestBody TicketCreateDto createDto) {
        return service.create(createDto);
    }

    @GetMapping("/{id}")
    public TicketReadDto get(@PathVariable("id") UUID id) {
        return service.getById(id);
    }

    @PatchMapping("/{id}/assign")
    public TicketReadDto updateAssignee(@PathVariable("id") UUID id,
                                        @RequestBody UpdateAssigneeDto dto,
                                        @AuthenticationPrincipal UserPrincipal principal) {
        return service.updateAssignee(id, dto, principal);
    }

    @PatchMapping("/{id}/execute")
    public TicketReadDto execute(@PathVariable("id") UUID id,
                                 @RequestBody UpdateTicketStatusDto dto,
                                 @AuthenticationPrincipal UserPrincipal principal) {
        return service.updateStatus(id, dto, principal);
    }
}
