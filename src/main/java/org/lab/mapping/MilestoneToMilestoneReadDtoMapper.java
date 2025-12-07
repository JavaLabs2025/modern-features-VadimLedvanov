package org.lab.mapping;

import org.lab.dto.CodeNameDto;
import org.lab.dto.MilestoneReadDto;
import org.lab.model.Milestone;
import org.lab.model.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface MilestoneToMilestoneReadDtoMapper {
    @Mapping(target = "project", source = "project", qualifiedByName = "mapProject")
    MilestoneReadDto map(Milestone source);

    @Named("mapProject")
    default CodeNameDto mapProject(Project project) {
        return new CodeNameDto(project.getId(), project.getName());
    }
}
