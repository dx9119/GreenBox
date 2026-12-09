package com.ukhanov.greenbox.manager.move;

import com.ukhanov.greenbox.pool.command.MoveCommand;
import com.ukhanov.greenbox.config.game.GameLogger;
import com.ukhanov.greenbox.exception.GameException;
import com.ukhanov.greenbox.model.player.dto.PlayerGL;
import com.ukhanov.greenbox.model.position.PositionMapper;
import com.ukhanov.greenbox.pool.CommandPool;
import com.ukhanov.greenbox.pool.PlayerPool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class MoveController {
    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;
    @Autowired
    private PlayerPool playerPool;
    @Autowired
    private PositionMapper positionMapper;
    @Autowired
    private CommandPool<MoveCommand> movementPool;

    @MessageMapping("api/v1/player/move")
    public void processMoveRequest (Principal principal, @Payload MoveCommand moveCommand){
        PlayerGL playerGL = playerPool.getPlayer(principal.getName()).orElseThrow(
                ()-> GameException.notFound("Игрок не в бассейне", principal.getName())
        );

        GameLogger.statistic(principal.getName()+"move",moveCommand.getTime());
        movementPool.addCommand(playerGL.getName(), moveCommand);
        GameLogger.info(playerGL.getName()+" направил цель для перемещения "+moveCommand.toString());
    }
}
