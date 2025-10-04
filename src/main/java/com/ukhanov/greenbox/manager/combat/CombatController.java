package com.ukhanov.greenbox.manager.combat;

import com.ukhanov.greenbox.pool.command.AttackCommand;
import com.ukhanov.greenbox.config.game.GameLogger;
import com.ukhanov.greenbox.exception.GameException;
import com.ukhanov.greenbox.manager.combat.dto.AttackRevoke;
import com.ukhanov.greenbox.manager.combat.dto.RevokeStatus;
import com.ukhanov.greenbox.model.player.dto.PlayerGL;
import com.ukhanov.greenbox.pool.CommandPool;
import com.ukhanov.greenbox.pool.PlayerPool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class CombatController {

    @Autowired
    private PlayerPool playerPool;
    @Autowired
    private CommandPool<AttackCommand> attackPool;
    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @MessageMapping("api/v1/player/attack")
    public void combatInit (Principal principal, @Payload AttackCommand attackCommand){
        PlayerGL playerGL = playerPool.getPlayer(principal.getName()).orElseThrow(
                ()-> GameException.notFound("Игрок не в бассейне", principal.getName())
        );
        GameLogger.statistic(principal.getName()+" attack ",attackCommand.getTime());
        GameLogger.info(attackCommand.toString());

        if(attackPool.getAllCommands(playerGL.getName()).size() > 8){
            simpMessagingTemplate.convertAndSendToUser(playerGL.getName(),"/topic/combat",new AttackRevoke(
                    playerGL.getName(),
                    attackCommand.getTargetNick(),
                    RevokeStatus.QUEUE_LIMIT)
            );

            GameLogger.warn(playerGL.getName()+" спамит атаками");
        } else {
            attackPool.addCommand(playerGL.getName(),attackCommand);
        }

    }

}
