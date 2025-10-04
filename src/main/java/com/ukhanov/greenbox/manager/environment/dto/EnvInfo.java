package com.ukhanov.greenbox.manager.environment.dto;

import com.ukhanov.greenbox.model.player.dto.PlayerInfo;
import com.ukhanov.greenbox.model.position.Position;

import java.util.Map;

public class EnvInfo {
    private Position myPos;
    private Position myTargetPos;
    private Map<PlayerInfo, Position> otherPlayer;

}
