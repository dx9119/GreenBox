package com.ukhanov.greenbox.model.player.dto;

import com.ukhanov.greenbox.model.weapon.dto.WeaponInfo;

/**
 * Личная информация о персонаже для его личного WS-топика (/topic/info):
 * сам персонаж и характеристики текущего оружия (в т.ч. дальность —
 * радиус поражения для отрисовки у клиента).
 * Радиусы оружия ДРУГИХ игроков сюда не входят — это личные данные.
 */
public class CharacterInfo {
    private final PlayerGL player;
    private final WeaponInfo weapon;

    public CharacterInfo(PlayerGL player, WeaponInfo weapon) {
        this.player = player;
        this.weapon = weapon;
    }

    public PlayerGL getPlayer() {
        return player;
    }

    public WeaponInfo getWeapon() {
        return weapon;
    }

    @Override
    public String toString() {
        return "CharacterInfo{player=" + player + ", weapon=" + weapon + '}';
    }
}
