package com.ukhanov.greenbox.world;

import com.ukhanov.greenbox.config.game.GameLogger;
import com.ukhanov.greenbox.model.player.model.Player;
import com.ukhanov.greenbox.model.player.repository.PlayerRepo;
import com.ukhanov.greenbox.model.position.Position;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class PlayerInitializer implements CommandLineRunner {

    @Autowired
    private PlayerRepo playerRepo;

    @Override
    public void run(String... args) throws Exception {

        // Игроки
        if (playerRepo.findByName("user1").isEmpty()) {
            Player user1 = new Player();
            user1.setName("user1");
            user1.setHP(15.0);
            user1.setMaxHP(15.0);
            user1.setOnline(false);
            user1.setPosition(new Position(2,0,0));
            playerRepo.save(user1);
            GameLogger.info("Игрок 1 - создан и сохранен в БД");
            GameLogger.info(user1.toString());
        }

        if (playerRepo.findByName("user2").isEmpty()) {
            Player user2 = new Player();
            user2.setName("user2");
            user2.setHP(15.0);
            user2.setMaxHP(15.0);
            user2.setOnline(false);
            user2.setPosition(new Position(1,0,0));
            playerRepo.save(user2);
            GameLogger.info("Игрок 2 - создан и сохранен в БД");
            GameLogger.info(user2.toString());
        }

        if (playerRepo.findByName("user3").isEmpty()) {
            Player user3 = new Player();
            user3.setName("user3");
            user3.setHP(110.0);
            user3.setMaxHP(110.0);
            user3.setOnline(false);
            user3.setPosition(new Position(3,0,0));
            playerRepo.save(user3);
            GameLogger.info("Игрок 3 - создан и сохранен в БД");
            GameLogger.info(user3.toString());
        }

        if (playerRepo.findByName("user4").isEmpty()) {
            Player user4 = new Player();
            user4.setName("test");
            user4.setHP(10.0);
            user4.setMaxHP(10.0);
            user4.setOnline(false);
            user4.setPosition(new Position(4,0,0));
            playerRepo.save(user4);
            GameLogger.info("Игрок test - создан и сохранен в БД");
            GameLogger.info(user4.toString());
        }

    }
}
