package org.lab.dto;

import java.util.UUID;

public record BugReportCreateDto(
        UUID projectId,
        String title,
        String description,
        UUID assigneeId
) {
}
