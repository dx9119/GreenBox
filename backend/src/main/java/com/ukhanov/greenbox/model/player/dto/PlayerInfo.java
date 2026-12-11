package com.ukhanov.greenbox.model.player.dto;


import com.ukhanov.greenbox.model.position.Position;

import java.util.Objects;

public class PlayerInfo {
    private final String name;
    private final Double HP;
    private final Long winCount;
    private final Integer speed;
    private final Position position;

    public PlayerInfo(String name, Double HP, Long winCount, Integer speed, Position position) {
        this.name = name;
        this.HP = HP;
        this.winCount = winCount;
        this.speed = speed;
        this.position = position;
    }

    public Position getPosition() {
        return position;
    }

    public String getName() {
        return name;
    }

    public Double getHP() {
        return HP;
    }

    public Long getWinCount() {
        return winCount;
    }

    public Integer getSpeed() {
        return speed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlayerInfo entity = (PlayerInfo) o;
        return Objects.equals(this.name, entity.name) &&
                Objects.equals(this.HP, entity.HP) &&
                Objects.equals(this.winCount, entity.winCount);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, HP, winCount);
    }

    @Override
    public String toString() {
        return "PlayerInfo{" +
                "name='" + name + '\'' +
                ", HP=" + HP +
                ", winCount=" + winCount +
                ", speed=" + speed +
                ", position=" + position +
                '}';
    }
}