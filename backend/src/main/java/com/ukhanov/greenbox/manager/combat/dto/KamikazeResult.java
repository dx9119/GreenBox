package com.ukhanov.greenbox.manager.combat.dto;

public class KamikazeResult {
    private String message;

    public KamikazeResult(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "KamikazeResult{" +
                ", message='" + message + '\'' +
                '}';
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
