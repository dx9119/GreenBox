package com.ukhanov.greenbox.config.websocket;

import com.ukhanov.greenbox.config.game.GameLogger;
import com.ukhanov.greenbox.exception.GameException;
import com.ukhanov.greenbox.model.player.dto.PlayerGL;
import com.ukhanov.greenbox.model.player.mapper.PlayerMapper;
import com.ukhanov.greenbox.model.player.model.Player;
import com.ukhanov.greenbox.model.player.repository.PlayerRepo;
import com.ukhanov.greenbox.model.player.service.PlayerDomainService;
import com.ukhanov.greenbox.pool.PlayerPool;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.Principal;

@Component
public class WebSocketEvent {

    @Autowired
    private PlayerRepo playerRepo;
    @Autowired
    private PlayerMapper playerMapper;
    @Autowired
    private PlayerPool playerPool;
    @Autowired
    private PlayerDomainService playerDomainService;

    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @EventListener
    public void handleWebSocketInitConnect (SessionConnectEvent event){
        GameLogger.info("Попытка установки соединения");
        SessionInfo sessionInfo = grabSessionInfo(event);
        GameLogger.info("Игрок: "+sessionInfo.getUsername());
        GameLogger.info("Сессия: "+sessionInfo.getSessionId());
        GameLogger.info("Хост: "+sessionInfo.getHost());

    }

    @EventListener
    public void handleWebSocketOkConnected (SessionConnectedEvent event){
        GameLogger.info("Соединение установлено");
        SessionInfo sessionInfo = grabSessionInfo(event);
        registerConnectedPlayer(sessionInfo.getUsername());

    }

    @EventListener
    public void handleWebSocketDisconnect (SessionDisconnectEvent event){
        GameLogger.info("Соединение закрыто");
        SessionInfo sessionInfo = grabSessionInfo(event);
        unregisterDisconnectedPlayer(sessionInfo.getUsername());

    }

    @EventListener
    public void handleWebSocketSubscribe(SessionSubscribeEvent event) {
        GameLogger.info("Клиент подписался");
        SessionInfo sessionInfo = grabSessionInfo(event);

        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String destination = accessor.getDestination();

        GameLogger.info(sessionInfo.getUsername()+" Подписался на: "+destination);
    }


    @EventListener
    public void handleWebSocketUnsubscribe (SessionUnsubscribeEvent event){
        GameLogger.info("Клиент отписался");
        SessionInfo sessionInfo = grabSessionInfo(event);

        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());

    }

    private SessionInfo grabSessionInfo(AbstractSubProtocolEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String stompSessionId = headerAccessor.getSessionId();
        String host = headerAccessor.getHost();
        String hash = genSessionHash(stompSessionId, host);

        Principal principal = headerAccessor.getUser();
        if (principal == null) {
            throw GameException.notFound("principal", "null");
        }

        String username = principal.getName();
        if (username == null) {
            throw GameException.notFound("principal.name", "null");
        }

        GameLogger.info("Хеш: " + hash);
        return new SessionInfo(stompSessionId, host, username, hash);
    }


    @Transactional
    public void registerConnectedPlayer(String username) {
        Player player = playerRepo.findByNameAndOnlineFalse(username).orElseThrow(
                () -> GameException.notFound("Игрок",username)
        );
        GameLogger.info("Найден игрок: "+player.toString());
        player.setOnline(true);
        GameLogger.info("Статус изменен: "+player.getOnline());
        playerRepo.save(player);
        // Добавляем в пул
        PlayerGL playerGL = playerMapper.toPlayerGameLoop(player);
        playerPool.addPlayer(username, playerGL);
        GameLogger.info("Новое подключение: "+playerGL.getName()+"|"+playerGL.getPosition());


    }

    @Transactional
    public void unregisterDisconnectedPlayer(String username) {
        // Обновляем статус игрока
        Player player = playerRepo.findByNameAndOnlineTrue(username).orElseThrow(
                () -> GameException.notFound("Игрок",username)
        );
        player.setOnline(false);
        playerRepo.save(player);

        // Удаляем из пула
        playerPool.removePlayer(username);
    }

    public static String genSessionHash(String stompSessionId, String host) {
        String input = stompSessionId + ":" + host;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 алгоритм недоступен", e);
        }
    }
}
