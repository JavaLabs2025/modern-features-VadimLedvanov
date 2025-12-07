package org.lab.dto;

import java.util.List;
import java.util.UUID;

public record ProjectReadDto(
        UUID id,
        String name,
        List<ProjectMemberReadDto> members) {
}
