package org.lab.dto;

import org.lab.enums.MilestoneStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record MilestoneReadDto(
        UUID id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        MilestoneStatus status,
        CodeNameDto project,
        List<TicketShortReadDto> tickets
    ) {
}
