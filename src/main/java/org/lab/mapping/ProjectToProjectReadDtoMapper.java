package org.lab.mapping;

import org.lab.dto.CodeNameDto;
import org.lab.dto.ProjectReadDto;
import org.lab.model.Project;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", uses = {
        LabUserToLabUserReadDtoMapper.class,
        ProjectMemberToProjectMemberReadDtoMapper.class
})
public interface ProjectToProjectReadDtoMapper {
    ProjectReadDto map(Project source);
    List<CodeNameDto> mapList(List<Project> source);
}
