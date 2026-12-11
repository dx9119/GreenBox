package com.ukhanov.greenbox.exception;

public class GameException extends RuntimeException {

    public GameException(String message) {
        super(message);
    }

    public GameException(String message, Throwable cause) {
        super(message, cause);
    }

    public static GameException notFound(String entityType, String identifier) {
        return new GameException(String.format("%s Не найдено: %s", entityType, identifier));
    }

    public static GameException invalidAction(String reason) {
        return new GameException("Не удалось: " + reason);
    }

    public static GameException sessionError(String sessionId) {
        return new GameException("Проблемы с сессией ID: " + sessionId);
    }
}

