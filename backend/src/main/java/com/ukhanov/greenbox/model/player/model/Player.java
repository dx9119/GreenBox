package com.ukhanov.greenbox.model.player.model;

import com.ukhanov.greenbox.model.contract.HaveHP;
import com.ukhanov.greenbox.model.contract.HavePosition;
import com.ukhanov.greenbox.model.position.Position;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;


import java.util.Map;

@Entity
public class Player implements HaveHP, HavePosition {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Integer id;
    private String name = "noname";
    private Double HP = 12.0;
    /** Максимально доступное здоровье персонажа (потолок для лечения). */
    private Double maxHP = 15.0;
    @Version
    private Long version;
    private Double baseDamage=1.1;
    private Integer balance = 100;

    //Скорость - пауза в мс
    private Integer speed = 500;

    // Инвентарь
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "inventoryItems",
            joinColumns = @JoinColumn(
                    name = "InventoryOfPlayer"
            ))
    @MapKeyColumn(name = "item_id")
    @Column(name = "count")
    private Map<Long,Integer> inventoryItems;
    private Integer equippedWeaponId = 1; //дефотное оружие
    private Long deathCount = 0L;
    private Long winCount = 0L;
    @Enumerated(EnumType.STRING)
    private PlayerState playerState = PlayerState.CITY;

    @Embedded
    @NotNull
    private Position position = new Position(1,1,0);

    private Boolean online;
    private Boolean blocked;

    @Override
    public String toString() {
        return "Player{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", HP=" + HP +
                ", maxHP=" + maxHP +
                ", version=" + version +
                ", baseDamage=" + baseDamage +
                ", balance=" + balance +
                ", speed=" + speed +
                ", inventoryItems=" + inventoryItems +
                ", equippedWeaponId=" + equippedWeaponId +
                ", deathCount=" + deathCount +
                ", winCount=" + winCount +
                ", playerState=" + playerState +
                ", position=" + position +
                ", online=" + online +
                ", blocked=" + blocked +
                '}';
    }

    @Override
    public Double setHP(Double HP) {
        return this.HP=HP;
    }

    @Override
    public Double getHP() {
        return this.HP;
    }

    public Double getMaxHP() {
        return maxHP;
    }

    public void setMaxHP(Double maxHP) {
        this.maxHP = maxHP;
    }

    @Override
    public Position setPosition(Position position) {
        return this.position=position;
    }

    @Override
    public Position getPosition() {
        return this.position;
    }

    public Integer getSpeed() {
        return speed;
    }

    public void setSpeed(Integer speed) {
        this.speed = speed;
    }

    public Boolean getOnline() {
        return online;
    }

    public void setOnline(Boolean online) {
        this.online = online;
    }

    public Boolean getBlocked() {
        return blocked;
    }

    public void setBlocked(Boolean blocked) {
        this.blocked = blocked;
    }

    public void setBaseDamage(Double baseDamage) {
        this.baseDamage = baseDamage;
    }

    public PlayerState getPlayerState() {
        return playerState;
    }

    public void setPlayerState(PlayerState playerState) {
        this.playerState = playerState;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Double getHealth() {
        return HP;
    }

    public void setHealth(Double health) {
        this.HP = health;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public Double getBaseDamage() {
        return baseDamage;
    }

    public Integer getBalance() {
        return balance;
    }

    public void setBalance(Integer balance) {
        this.balance = balance;
    }

    public Map<Long, Integer> getInventoryItems() {
        return inventoryItems;
    }

    public void setInventoryItems(Map<Long, Integer> inventoryItems) {
        this.inventoryItems = inventoryItems;
    }

    public Integer getEquippedWeaponId() {
        return equippedWeaponId;
    }

    public void setEquippedWeaponId(Integer equippedWeaponId) {
        this.equippedWeaponId = equippedWeaponId;
    }

    public Long getDeathCount() {
        return deathCount;
    }

    public void setDeathCount(Long deathCount) {
        this.deathCount = deathCount;
    }

    public Long getWinCount() {
        return winCount;
    }

    public void setWinCount(Long winCount) {
        this.winCount = winCount;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


}