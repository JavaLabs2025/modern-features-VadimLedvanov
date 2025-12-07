package org.lab.mapping;

import org.lab.dto.CodeNameDto;
import org.lab.dto.TicketReadDto;
import org.lab.model.Milestone;
import org.lab.model.Project;
import org.lab.model.Ticket;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TicketToTicketReadDtoMapper {
    @Mapping(target = "milestone", source = "milestone", qualifiedByName = "mapMilestone")
    @Mapping(target = "project", source = "project", qualifiedByName = "mapProject")
    TicketReadDto map(Ticket source);

    @Mapping(target = "milestone", source = "milestone", qualifiedByName = "mapMilestone")
    @Mapping(target = "project", source = "project", qualifiedByName = "mapProject")
    List<TicketReadDto> mapList(List<Ticket> sourceList);

    @Named("mapMilestone")
    default CodeNameDto mapMilestone(Milestone milestone) {
        return new CodeNameDto(milestone.getId(), milestone.getName());
    }

    @Named("mapProject")
    default CodeNameDto mapProject(Project project) {
        return new CodeNameDto(project.getId(), project.getName());
    }
}
