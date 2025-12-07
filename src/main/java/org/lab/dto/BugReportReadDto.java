package org.lab.dto;

import org.lab.enums.BugStatus;

import java.util.UUID;

public record BugReportReadDto(
        UUID id,
        CodeNameDto project,
        String title,
        String description,
        LabUserReadDto createdBy,
        LabUserReadDto assignee,
        BugStatus status
) {
}
