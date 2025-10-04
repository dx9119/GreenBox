package com.ukhanov.greenbox.config.game;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class GameLogger {

    private static final ZoneId MSK_ZONE = ZoneId.of("Europe/Moscow");
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void log(String message) {
        String timestamp = ZonedDateTime.now(MSK_ZONE).format(FORMATTER);
        System.out.println("[" + timestamp + "] " + message);
    }

    public static void info(String message) {
        log("INFO: " + message);
    }

    public static void warn(String message) {
        log("WARN: " + message);
    }

    public static void error(String message) {
        log("ERROR: " + message);
    }

    public static void statistic(String message, Instant time) {
        long millis = Duration.between(time, Instant.now()).toMillis();
        log("LATENCY: " + message + " MC " + millis);
    }
}

