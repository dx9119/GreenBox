package com.ukhanov.greenbox.pool;

import com.ukhanov.greenbox.model.position.Position;
import com.ukhanov.greenbox.model.weapon.dto.WeaponGL;
import com.ukhanov.greenbox.model.weapon.dto.WeaponInfo;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WeaponPool {
    // Ключ - ник владельца, значение - его оружие
    private final Map<String, WeaponGL> ownerWeaponMap = new ConcurrentHashMap<>();
    private WeaponGL defaultWeapon = new WeaponGL(
            10000L,
            "Ракетная установка 01",
            2.5,
            2000L,
            1000,
            1.5,
            new Position(0,50000,0),
            false,
            10.0);

    public WeaponPool() {
        this.addWeapon("0609-default-gun",defaultWeapon);
    }

    public void addWeapon(String ownerName, WeaponGL weaponGL) {
        Objects.requireNonNull(ownerName, "Имя владельца обязательно");
        Objects.requireNonNull(weaponGL, "Оружие обязательно");
        this.ownerWeaponMap.put(ownerName, weaponGL);
    }

    public WeaponGL getDefaultWeapon(){
        return this.ownerWeaponMap.get("0609-default-gun");
    }

    /** Информация о дефолтном оружии для отправки клиенту (личный топик). */
    public WeaponInfo getDefaultWeaponInfo() {
        WeaponGL w = getDefaultWeapon();
        return new WeaponInfo(
                w.getName(), w.getDamage(), w.getShootSpeed(),
                w.getPrice(), w.getHpCost(), w.getVisible(), w.getDistance());
    }

    public int size() {
        return this.ownerWeaponMap.size();
    }

    public void clear() {
        this.ownerWeaponMap.clear();
    }

}