package com.ukhanov.greenbox.gameloop;

import com.ukhanov.greenbox.manager.combat.CombatService;
import com.ukhanov.greenbox.config.game.GameTimingConfig;
import com.ukhanov.greenbox.manager.environment.EnvService;
import com.ukhanov.greenbox.manager.heal.HealService;
import com.ukhanov.greenbox.manager.move.MoveService;
import com.ukhanov.greenbox.model.player.dto.PlayerGL;
import com.ukhanov.greenbox.model.player.mapper.PlayerMapper;
import com.ukhanov.greenbox.model.player.model.Player;
import com.ukhanov.greenbox.model.player.repository.PlayerRepo;
import com.ukhanov.greenbox.pool.PlayerPool;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class GameLoop {
    @Autowired
    private PlayerPool playerPool;
    @Autowired
    private CombatService combatService;
    @Autowired
    private EnvService envService;
    @Autowired
    private MoveService moveService;
    @Autowired
    private PlayerMapper playerMapper;
    @Autowired
    private PlayerRepo playerRepo;
    @Autowired
    private HealService healService;

    // Пул потоков для обработки игроков
    private final ExecutorService executorService = Executors.newFixedThreadPool(
            Runtime.getRuntime().availableProcessors()
    );

    @Scheduled(fixedRate = GameTimingConfig.GAME_TICK_MS)
    public void loop() {
        healService.applyTick(); // постепенное лечение победителей
        spawnThreads();
    }

    @Scheduled(fixedDelay = GameTimingConfig.SAVE_INTERVAL_MS)
    @Transactional
    public void savePlayerLoop() {
        for (PlayerGL playerGL : playerPool.getAllPlayers()) {
            Optional<Player> optTarget = playerRepo.findByName(playerGL.getName());
            Player target;
            if (optTarget.isPresent()) {
                target = optTarget.get();
                // Обновляем существующий
                target.setHP(playerGL.getHP());
                target.setPosition(playerGL.getPosition());
                playerRepo.save(target);
            }
        }
    }

    private void spawnThreads() {
        // Получаем имена игроков
        Set<String> playerNames = new HashSet<>(playerPool.getPlayerMap().keySet());
        if (playerNames.isEmpty()) {
            return;
        }

        // Создаём задачи для каждого игрока по имени
        List<Runnable> tasks = new ArrayList<>();
        for (String playerName : playerNames) {
            tasks.add(() -> processPlayer(playerName));
        }

        // Выполняем задачи в пуле потоков
        for (Runnable task : tasks) {
            executorService.submit(task);
        }
    }

    private void processPlayer(String playerName) {
        // Атомарно получаем и проверяем игрока
        Optional<PlayerGL> playerOpt = playerPool.getPlayer(playerName);
        if (playerOpt.isEmpty() || playerOpt.get().getHP() <= 0) {
            return; // Игрок мертв или удален
        }

        moveService.applyMovementStep(playerName);    // движение
        combatService.singleAttackInit(playerName);  // атака
        envService.calculateEnv(playerName);         // окружение
    }

}