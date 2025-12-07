package org.lab.dto;

import org.lab.enums.ProjectRole;

import java.util.UUID;

public record AddUserToProjectDto(UUID newUserId, ProjectRole role) {
}
