package com.ukhanov.greenbox.pool;


import com.ukhanov.greenbox.model.player.dto.PlayerGL;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;

@Component
public class PlayerPool {
    private final Map<String, PlayerGL> playerMap = new ConcurrentHashMap<>();

    public void addPlayer(String name, PlayerGL player) {
        Objects.requireNonNull(name, "Имя игрока обязательно");
        Objects.requireNonNull(player, "Игрок обязателен");
        this.playerMap.put(name, player);
    }

    public void removePlayer(String name) {
        this.playerMap.remove(name);
    }

    public Optional<PlayerGL> getPlayer(String name) {
        return Optional.ofNullable(this.playerMap.get(name));
    }

    public Map<String, PlayerGL> getPlayerMap() {
        return this.playerMap;
    }


    public Set<PlayerGL> getAllPlayers() {
        return new HashSet<>(this.playerMap.values());
    }


    public boolean updatePlayer(String name, UnaryOperator<PlayerGL> updater) {
        Objects.requireNonNull(name, "Имя игрока обязательно");
        Objects.requireNonNull(updater, "Функция обновления обязательна");

        PlayerGL current = this.playerMap.get(name);
        if (current == null) {
            return false;
        }

        this.playerMap.computeIfPresent(name, (k, v) -> updater.apply(v));
        return true;
    }


    public boolean updatePosition(String name, int x, int y, int z) {
        return updatePlayer(name, player -> {
            player.getPosition().setX(x);
            player.getPosition().setY(y);
            player.getPosition().setZ(z);
            return player;
        });
    }

}