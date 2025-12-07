package org.lab.dto;

import org.lab.enums.TicketStatus;

import java.util.UUID;

public record TicketReadDto(
        UUID id,
        CodeNameDto project,
        CodeNameDto milestone,
        String title,
        String description,
        LabUserReadDto assignee,
        TicketStatus status
    ) {
}
