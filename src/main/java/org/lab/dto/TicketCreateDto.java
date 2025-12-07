package org.lab.dto;

import java.util.UUID;

public record TicketCreateDto(
        UUID projectId,
        UUID milestoneId,
        String title,
        String description,
        UUID assigneeId
) {
}
