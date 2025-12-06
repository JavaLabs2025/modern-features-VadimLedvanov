package org.lab.dto;

import org.lab.enums.BugStatus;
import org.lab.model.LabUser;
import org.lab.model.Project;

import java.util.UUID;

public record BugReportReadDto(
        UUID id,
        UUID projectId,
        String title,
        String description,
        String createdBy,
        String assignedTo,
        BugStatus status
) {
}
