package com.ukhanov.greenbox.pool;

import org.springframework.stereotype.Component;

import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;


@Component
public class CommandPool<T> {

    private final Map<String, Deque<T>> playerCommandMap = new ConcurrentHashMap<>();

    public void addCommand(String playerName, T command) {
        if (playerName == null || command == null) return;
        playerCommandMap.computeIfAbsent(playerName, k -> new ConcurrentLinkedDeque<>()).addLast(command);
    }

    // Удаляет конкретную команду
    public boolean removeCommand(String playerName, T command) {
        Deque<T> queue = playerCommandMap.get(playerName);
        return queue != null && queue.remove(command);
    }


    // Получает все команды игрока
    public Deque<T> getAllCommands(String playerName) {
        return playerCommandMap.getOrDefault(playerName, new ConcurrentLinkedDeque<>());
    }


}