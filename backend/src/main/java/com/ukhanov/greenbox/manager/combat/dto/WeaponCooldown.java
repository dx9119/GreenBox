package com.ukhanov.greenbox.manager.combat.dto;

public class WeaponCooldown {
    private String from;
    private Long timeToLeft;
    private Boolean ready;

    public WeaponCooldown(String from, Long timeToLeft, Boolean ready) {
        this.from = from;
        this.timeToLeft = timeToLeft;
        this.ready = ready;
    }

    @Override
    public String toString() {
        return "WeaponCooldown{" +
                "from='" + from + '\'' +
                ", timeToLeft=" + timeToLeft +
                ", ready=" + ready +
                '}';
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }


    public Long getTimeToLeft() {
        return timeToLeft;
    }

    public void setTimeToLeft(Long timeToLeft) {
        this.timeToLeft = timeToLeft;
    }

    public Boolean getReady() {
        return ready;
    }

    public void setReady(Boolean ready) {
        this.ready = ready;
    }
}
