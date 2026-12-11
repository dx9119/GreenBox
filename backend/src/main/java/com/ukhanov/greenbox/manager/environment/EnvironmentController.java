package com.ukhanov.greenbox.manager.environment;

import com.ukhanov.greenbox.exception.GameException;
import com.ukhanov.greenbox.model.player.dto.CharacterInfo;
import com.ukhanov.greenbox.model.player.dto.PlayerGL;
import com.ukhanov.greenbox.pool.PlayerPool;
import com.ukhanov.greenbox.pool.WeaponPool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class EnvironmentController {

    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @Autowired
    private PlayerPool playerPool;

    @Autowired
    private WeaponPool weaponPool;

    @MessageMapping("api/v1/player/info")
    public void initPlayer (Principal principal){
        PlayerGL playerGL = playerPool.getPlayer(principal.getName()).orElseThrow(
                ()-> GameException.notFound("Игрок не в бассейне", principal.getName())
        );
        // личный топик: персонаж + характеристики его оружия
        simpMessagingTemplate.convertAndSendToUser(playerGL.getName(), "/topic/info",
                new CharacterInfo(playerGL, weaponPool.getDefaultWeaponInfo()));
    }
}
