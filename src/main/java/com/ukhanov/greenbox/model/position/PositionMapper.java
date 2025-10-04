package com.ukhanov.greenbox.model.position;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface PositionMapper {
    Position toEntity(PositionTargetDto positionTargetDto);

    PositionTargetDto toPositionTargetDto(Position position);
}