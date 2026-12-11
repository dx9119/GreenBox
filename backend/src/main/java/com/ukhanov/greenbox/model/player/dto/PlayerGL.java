package com.ukhanov.greenbox.model.player.dto;

import com.ukhanov.greenbox.model.player.model.PlayerState;
import com.ukhanov.greenbox.model.position.Position;


import java.util.Map;
import java.util.Objects;

public class PlayerGL {
    private Integer id;
    private String name;
    private Double HP;
    private Double maxHP;
    private Double baseDamage;
    private Integer balance;
    private Integer speed;
    private Map inventoryItems;
    private Integer equippedWeaponId;
    private Long deathCount;
    private Long winCount;
    private PlayerState playerState;
    private Position position;

    public PlayerGL(Integer id, String name, Double HP, Double maxHP, Double baseDamage, Integer balance, Integer speed, Map inventoryItems, Integer equippedWeaponId, Long deathCount, Long winCount, PlayerState playerState, Position position) {
        this.id = id;
        this.name = name;
        this.HP = HP;
        this.maxHP = maxHP;
        this.baseDamage = baseDamage;
        this.balance = balance;
        this.speed = speed;
        this.inventoryItems = inventoryItems;
        this.equippedWeaponId = equippedWeaponId;
        this.deathCount = deathCount;
        this.winCount = winCount;
        this.playerState = playerState;
        this.position = position;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Double getHP() {
        return HP;
    }

    public Double getMaxHP() {
        return maxHP;
    }

    public void setMaxHP(Double maxHP) {
        this.maxHP = maxHP;
    }

    public Double getBaseDamage() {
        return baseDamage;
    }

    public Integer getBalance() {
        return balance;
    }

    public Integer getSpeed() {
        return speed;
    }

    public Map getInventoryItems() {
        return inventoryItems;
    }

    public Integer getEquippedWeaponId() {
        return equippedWeaponId;
    }

    public Long getDeathCount() {
        return deathCount;
    }

    public Long getWinCount() {
        return winCount;
    }

    public PlayerState getPlayerState() {
        return playerState;
    }

    public Position getPosition() {
        return position;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setHP(Double HP) {
        this.HP = HP;
    }

    public void setBaseDamage(Double baseDamage) {
        this.baseDamage = baseDamage;
    }

    public void setBalance(Integer balance) {
        this.balance = balance;
    }

    public void setSpeed(Integer speed) {
        this.speed = speed;
    }

    public void setInventoryItems(Map inventoryItems) {
        this.inventoryItems = inventoryItems;
    }

    public void setEquippedWeaponId(Integer equippedWeaponId) {
        this.equippedWeaponId = equippedWeaponId;
    }

    public void setDeathCount(Long deathCount) {
        this.deathCount = deathCount;
    }

    public void setWinCount(Long winCount) {
        this.winCount = winCount;
    }

    public void setPlayerState(PlayerState playerState) {
        this.playerState = playerState;
    }

    public synchronized void setPosition(Position position) {
        this.position = position;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlayerGL entity = (PlayerGL) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.name, entity.name) &&
                Objects.equals(this.HP, entity.HP) &&
                Objects.equals(this.maxHP, entity.maxHP) &&
                Objects.equals(this.baseDamage, entity.baseDamage) &&
                Objects.equals(this.balance, entity.balance) &&
                Objects.equals(this.speed, entity.speed) &&
                Objects.equals(this.inventoryItems, entity.inventoryItems) &&
                Objects.equals(this.equippedWeaponId, entity.equippedWeaponId) &&
                Objects.equals(this.deathCount, entity.deathCount) &&
                Objects.equals(this.winCount, entity.winCount) &&
                Objects.equals(this.playerState, entity.playerState) &&
                Objects.equals(this.position, entity.position);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, HP, maxHP, baseDamage, balance, speed, inventoryItems, equippedWeaponId, deathCount, winCount, playerState, position);
    }

    @Override
    public String toString() {
        return "PlayerGL{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", HP=" + HP +
                ", maxHP=" + maxHP +
                ", baseDamage=" + baseDamage +
                ", balance=" + balance +
                ", speed=" + speed +
                ", inventoryItems=" + inventoryItems +
                ", equippedWeaponId=" + equippedWeaponId +
                ", deathCount=" + deathCount +
                ", winCount=" + winCount +
                ", playerState=" + playerState +
                ", position=" + position +
                '}';
    }
}