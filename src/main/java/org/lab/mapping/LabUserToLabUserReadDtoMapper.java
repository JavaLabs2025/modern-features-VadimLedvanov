package org.lab.mapping;

import org.lab.dto.LabUserReadDto;
import org.lab.model.LabUser;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LabUserToLabUserReadDtoMapper {
    LabUserReadDto map(LabUser source);
}
