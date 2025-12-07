package org.lab.mapping;

import org.lab.dto.BugReportReadDto;
import org.lab.dto.CodeNameDto;
import org.lab.model.BugReport;
import org.lab.model.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BugReportToBugReportReadDtoMapper {
    @Mapping(target = "project", source = "project", qualifiedByName = "mapProject")
    BugReportReadDto map(BugReport source);

    @Mapping(target = "project", source = "project", qualifiedByName = "mapProject")
    List<BugReportReadDto> mapList(List<BugReport> sourceList);

    @Named("mapProject")
    default CodeNameDto mapProject(Project project) {
        return new CodeNameDto(project.getId(), project.getName());
    }
}

