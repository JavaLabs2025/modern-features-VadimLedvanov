package org.lab.mapping;

import org.lab.dto.ProjectMemberReadDto;
import org.lab.model.ProjectMember;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProjectMemberToProjectMemberReadDtoMapper {
    ProjectMemberReadDto map(ProjectMember source);
}
