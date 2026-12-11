package com.ukhanov.greenbox.manager.move;

import com.ukhanov.greenbox.pool.command.MoveCommand;
import com.ukhanov.greenbox.config.game.GameLogger;
import com.ukhanov.greenbox.config.game.GameTimingConfig;
import com.ukhanov.greenbox.model.player.dto.PlayerGL;
import com.ukhanov.greenbox.model.position.Position;
import com.ukhanov.greenbox.pool.CommandPool;
import com.ukhanov.greenbox.pool.PlayerPool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;


import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.Deque;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MoveService {
    @Autowired
    private CommandPool<MoveCommand> movementPool;
    @Autowired
    private PlayerPool playerPool;
    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    private final Map<String, Instant> lastMoveTimes = new ConcurrentHashMap<>();

    public void applyMovementStep(String playerName) {
        Deque<MoveCommand> moveCommands = movementPool.getAllCommands(playerName);
        if (moveCommands.isEmpty()) {
            return;
        }

        // Находим самую новую команду
        MoveCommand newestCommand = moveCommands.stream()
                .max(Comparator
                        .comparing(MoveCommand::getTime)
                        .thenComparing(MoveCommand::getPriority))
                .orElse(null);

        // Если новая команда найдена, очищаем очередь и оставляем только её
        if (newestCommand != null) {
            synchronized (moveCommands) {
                moveCommands.clear();
                moveCommands.add(newestCommand);
            }
        }

        // получаем игрока для движения
        Optional<PlayerGL> playerOpt = playerPool.getPlayer(playerName);
        if (playerOpt.isEmpty()) {
            return;
        }

        PlayerGL playerGL = playerOpt.get();
        Position currentPos = playerGL.getPosition();
        long acceptSpeed = playerGL.getSpeed();
        Instant lastTime = lastMoveTimes.getOrDefault(playerName, Instant.EPOCH);
        Instant now = Instant.now();

        // Проверяем интервал (с учётом тика игрового цикла)
        if (Duration.between(lastTime, now).toMillis()
                < GameTimingConfig.stepIntervalMs(acceptSpeed)) {
            return;
        }

        lastMoveTimes.put(playerName, now);

        int dx = newestCommand.getTargetPos().getX() - currentPos.getX();
        int dz = newestCommand.getTargetPos().getZ() - currentPos.getZ();

        // Если уже в целевой позиции - удаляем команду
        if (dx == 0 && dz == 0) {
            removeMoveCommand(playerName, newestCommand);
            return;
        }

        // Выполняем шаг движения
        int stepX = Integer.signum(dx) * GameTimingConfig.MOVE_STEP;
        int stepZ = Integer.signum(dz) * GameTimingConfig.MOVE_STEP;

        Position newPos = new Position(
                currentPos.getX() + stepX,
                currentPos.getY(),
                currentPos.getZ() + stepZ
        );

        // обновляем позицию игрока
        playerPool.updatePosition(playerName, newPos.getX(), newPos.getY(), newPos.getZ());

        // Отправляем новую позицию клиенту
        simpMessagingTemplate.convertAndSendToUser(
                playerName,
                "/topic/position",
                newPos
        );
        GameLogger.info(playerName + " Шаг " + newPos);

        // Если достигли целевой позиции - удаляем команду
        if (newPos.equals(newestCommand.getTargetPos())) {
            removeMoveCommand(playerName, newestCommand);
        }
    }

    private void removeMoveCommand(String playerName, MoveCommand command) {
        Deque<MoveCommand> moveCommands = movementPool.getAllCommands(playerName);
        synchronized (moveCommands) {
            moveCommands.remove(command);
        }
    }
}