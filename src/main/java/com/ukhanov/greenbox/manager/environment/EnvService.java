package com.ukhanov.greenbox.manager.environment;

import com.ukhanov.greenbox.manager.environment.dto.VisibleObject;
import com.ukhanov.greenbox.model.player.dto.PlayerGL;
import com.ukhanov.greenbox.pool.PlayerPool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EnvService {
    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;
    @Autowired
    private PlayerPool playerPool;
    @Autowired
    private VisibleService visibleService;

    // что видит игрок, общая конечная информация
    public void calculateEnv(String playerName) {
        Optional<PlayerGL> playerOpt = playerPool.getPlayer(playerName);
        if (playerOpt.isEmpty()) {
            return;
        }

        PlayerGL playerGL = playerOpt.get();
        VisibleObject visibleObject = new VisibleObject();
        visibleObject.setPlayer(visibleService.getVisPlayers(playerGL));
        visibleObject.setGameObjects(null);
        visibleObject.setEnemyInfos(null);
        visibleObject.setItems(null);
        visibleObject.setWeapons(null);
        visibleObject.setMine(null);
        visibleObject.setTerminal(null);

        simpMessagingTemplate.convertAndSendToUser(
                playerName,
                "/topic/env",
                visibleObject
        );
    }

}
