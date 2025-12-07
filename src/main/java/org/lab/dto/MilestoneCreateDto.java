package org.lab.dto;

import java.time.LocalDate;
import java.util.UUID;

public record MilestoneCreateDto(
        UUID projectId,
        String name,
        LocalDate startDate,
        LocalDate endDate
    ) {
}
