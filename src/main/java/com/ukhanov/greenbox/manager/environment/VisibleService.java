package com.ukhanov.greenbox.manager.environment;

import com.ukhanov.greenbox.model.player.dto.PlayerGL;
import com.ukhanov.greenbox.model.player.dto.PlayerInfo;
import com.ukhanov.greenbox.model.player.mapper.PlayerMapper;
import com.ukhanov.greenbox.model.position.Position;
import com.ukhanov.greenbox.pool.PlayerPool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class VisibleService {

    @Autowired
    private PlayerPool playerPool;

    @Autowired
    private PlayerMapper playerMapper;

    private Set<Position> getVisiblePos(PlayerGL playerGL, int visibilityRange) {
        Position currentPos = playerGL.getPosition();
        Set<Position> visiblePositions = new HashSet<>();

        int currentX = currentPos.getX();
        int currentY = currentPos.getY();
        int currentZ = currentPos.getZ();

        for (int dx = -visibilityRange; dx <= visibilityRange; dx++) {
            for (int dz = -visibilityRange; dz <= visibilityRange; dz++) {
                int newX = currentX + dx;
                int newZ = currentZ + dz;
                // Передаем Y как есть из текущей позиции
                visiblePositions.add(new Position(newX, currentY, newZ));
            }
        }

        return visiblePositions;
    }

    public List<PlayerInfo> getVisPlayers(PlayerGL currentPlayer) {
        Set<Position> positions = getVisiblePos(currentPlayer, 30);
        List<PlayerInfo> playerInfos = new ArrayList<>();

        for (PlayerGL otherPlayer : playerPool.getAllPlayers()) {
            Position pos = otherPlayer.getPosition();
            if (positions.contains(pos)) {
                playerInfos.add(playerMapper.toPlayerInfo(otherPlayer));
            }
        }

        playerInfos.remove(playerMapper.toPlayerInfo(currentPlayer));

        return playerInfos;
    }



}
