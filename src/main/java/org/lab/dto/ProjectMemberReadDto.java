package org.lab.dto;

import org.lab.enums.ProjectRole;

public record ProjectMemberReadDto(LabUserReadDto labUser, ProjectRole role) {
}
