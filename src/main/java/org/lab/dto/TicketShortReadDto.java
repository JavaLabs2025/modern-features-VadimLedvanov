package org.lab.dto;

import org.lab.enums.TicketStatus;

import java.util.UUID;

public record TicketShortReadDto(
        UUID id,
        String title,
        String description,
        LabUserReadDto assignee,
        TicketStatus status
) {
}
