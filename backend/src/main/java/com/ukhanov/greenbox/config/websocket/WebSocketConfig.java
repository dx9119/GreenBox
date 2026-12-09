package com.ukhanov.greenbox.config.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // брокер для подписки
        config.enableSimpleBroker("/topic", "/queue", "/combat", "/move");

        // Префикс для приватных сообщений
        // Spring сам подставляет имя пользователя, если он аутентифицирован.
        // Ответ сервера - /user/{username}/queue/messages
        // Подпись клиента - /user/queue/messages
        // convertAndSendToUser
        config.setUserDestinationPrefix("/user");

        // Префикс для отправки сообщений с клиента
        // /user/queue/messages
        config.setApplicationDestinationPrefixes("/app");

    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Точка подключения WebSocket
        registry.addEndpoint("/ws-game/websocket")
                .setAllowedOriginPatterns("*");
    }


}
