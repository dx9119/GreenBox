package com.ukhanov.greenbox.model.player.service;

import com.ukhanov.greenbox.exception.GameException;
import com.ukhanov.greenbox.model.player.model.Player;
import com.ukhanov.greenbox.model.player.model.PlayerState;
import com.ukhanov.greenbox.model.player.repository.PlayerRepo;
import com.ukhanov.greenbox.model.position.Position;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PlayerDomainService {
    @Autowired
    private PlayerRepo playerRepo;

    private Player getPlayer(String name) {
        Player playerON = playerRepo.findByNameAndOnlineTrue(name).orElseThrow(
                () -> GameException.notFound("Player", name)
        );

        if (Boolean.TRUE.equals(playerON.getBlocked())) {
            throw GameException.sessionError("Игрок заблокирован");
        }
        if (Boolean.TRUE.equals(playerON.getOnline())) {
            throw GameException.sessionError("Игрок уже в игре");
        }

        return playerON;
    }

    @Transactional
    public void updateHP(String name, Double hp) {
        Player player = getPlayer(name);
        player.setHP(hp);
    }

    @Transactional
    public void updateBaseDamage(String name, Double baseDamage) {
        Player player = getPlayer(name);
        player.setBaseDamage(baseDamage);
    }

    @Transactional
    public void updateBalance(String name, Integer balance) {
        Player player = getPlayer(name);
        player.setBalance(balance);
    }

    @Transactional
    public void updateInventory(String name, Map<Long, Integer> inventoryItems) {
        Player player = getPlayer(name);
        player.setInventoryItems(inventoryItems);
    }

    @Transactional
    public void updateEquippedWeapon(String name, Integer weaponId) {
        Player player = getPlayer(name);
        player.setEquippedWeaponId(weaponId);
    }

    @Transactional
    public void updateDeathCount(String name, Long deathCount) {
        Player player = getPlayer(name);
        player.setDeathCount(deathCount);
    }

    @Transactional
    public void updateWinCount(String name, Long winCount) {
        Player player = getPlayer(name);
        player.setWinCount(winCount);
    }

    @Transactional
    public void updatePlayerState(String name, PlayerState state) {
        Player player = getPlayer(name);
        player.setPlayerState(state);
    }

    @Transactional
    public Player updateOnlineStatus(String name, Boolean online) {
        Player player = getPlayer(name);
        player.setOnline(online);
        return player;
    }

    @Transactional
    public void updateBlockedStatus(String name, Boolean blocked) {
        Player player = getPlayer(name);
        player.setBlocked(blocked);
    }

    @Transactional
    public void updateName(String currentName, String newName) {
        Player player = getPlayer(currentName);
        player.setName(newName);
    }

    @Transactional
    public void updatePosition(String name, Position position) {
        Player player = getPlayer(name);
        player.setPosition(position);
    }
}
