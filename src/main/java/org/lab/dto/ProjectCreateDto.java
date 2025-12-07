package org.lab.dto;

import java.util.UUID;

public record ProjectCreateDto(String name, UUID userId) {
}
