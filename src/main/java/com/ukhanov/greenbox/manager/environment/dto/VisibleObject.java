package com.ukhanov.greenbox.manager.environment.dto;

import com.ukhanov.greenbox.model.enemy.dto.EnemyInfo;
import com.ukhanov.greenbox.model.gameobject.dto.GameObjectInfo;
import com.ukhanov.greenbox.model.item.dto.ItemInfo;
import com.ukhanov.greenbox.model.mine.dto.MineInfo;
import com.ukhanov.greenbox.model.player.dto.PlayerInfo;
import com.ukhanov.greenbox.model.terminal.dto.TerminalInfo;
import com.ukhanov.greenbox.model.weapon.dto.WeaponInfo;

import java.util.List;

public class VisibleObject {
    private List<PlayerInfo> player;
    private List<GameObjectInfo> gameObjects;
    private List<EnemyInfo> enemyInfos;
    private List<ItemInfo> items;
    private List<WeaponInfo> weapons;
    private List<MineInfo> mine;
    private List<TerminalInfo> terminal;

    @Override
    public String toString() {
        return "VisibleObject{" +
                "player=" + player +
                ", gameObjects=" + gameObjects +
                ", enemyInfos=" + enemyInfos +
                ", items=" + items +
                ", weapons=" + weapons +
                ", mine=" + mine +
                ", terminal=" + terminal +
                '}';
    }

    public List<PlayerInfo> getPlayer() {
        return player;
    }

    public void setPlayer(List<PlayerInfo> player) {
        this.player = player;
    }

    public List<GameObjectInfo> getGameObjects() {
        return gameObjects;
    }

    public void setGameObjects(List<GameObjectInfo> gameObjects) {
        this.gameObjects = gameObjects;
    }

    public List<EnemyInfo> getEnemyInfos() {
        return enemyInfos;
    }

    public void setEnemyInfos(List<EnemyInfo> enemyInfos) {
        this.enemyInfos = enemyInfos;
    }

    public List<ItemInfo> getItems() {
        return items;
    }

    public void setItems(List<ItemInfo> items) {
        this.items = items;
    }

    public List<WeaponInfo> getWeapons() {
        return weapons;
    }

    public void setWeapons(List<WeaponInfo> weapons) {
        this.weapons = weapons;
    }

    public List<MineInfo> getMine() {
        return mine;
    }

    public void setMine(List<MineInfo> mine) {
        this.mine = mine;
    }

    public List<TerminalInfo> getTerminal() {
        return terminal;
    }

    public void setTerminal(List<TerminalInfo> terminal) {
        this.terminal = terminal;
    }
}
