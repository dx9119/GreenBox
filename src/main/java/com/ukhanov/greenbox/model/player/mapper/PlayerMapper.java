package com.ukhanov.greenbox.model.player.mapper;

import com.ukhanov.greenbox.model.player.dto.PlayerGL;
import com.ukhanov.greenbox.model.player.dto.PlayerInfo;
import com.ukhanov.greenbox.model.player.model.Player;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;


@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface PlayerMapper {
    Player toEntity(PlayerGL playerGL);

    PlayerGL toPlayerGameLoop(Player player);

    PlayerInfo toPlayerInfo(PlayerGL playerGL);


}