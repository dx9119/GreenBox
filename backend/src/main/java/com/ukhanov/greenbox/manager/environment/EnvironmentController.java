package com.ukhanov.greenbox.manager.environment;

import com.ukhanov.greenbox.exception.GameException;
import com.ukhanov.greenbox.model.player.dto.PlayerGL;
import com.ukhanov.greenbox.pool.PlayerPool;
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

    @MessageMapping("api/v1/player/info")
    public void initPlayer (Principal principal){
        PlayerGL playerGL = playerPool.getPlayer(principal.getName()).orElseThrow(
                ()-> GameException.notFound("Игрок не в бассейне", principal.getName())
        );
        simpMessagingTemplate.convertAndSendToUser(playerGL.getName(),"/topic/info",playerGL);
    }
}
