package org.lab.mapping;

import org.lab.dto.BugReportReadDto;
import org.lab.model.BugReport;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface BugReportToBugReportReadDtoMapper {
    @Mappings(
        {
            @Mapping(target = "createdBy", expression = "java(source.getCreatedBy().getUsername())"),
            @Mapping(target = "assignedTo", expression = "java(source.getAssignedTo() != null ? source.getAssignedTo().getUsername() : null)"),
            @Mapping(target = "projectId", expression = "java(source.getProject().getId())")
        }
    )
    BugReportReadDto map(BugReport source);
}

