package com.ukhanov.greenbox.model.player.repository;

import com.ukhanov.greenbox.model.player.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlayerRepo extends JpaRepository<Player, Long> {
    Optional<Player> findByName(String name);
    Optional<Player> findByNameAndOnlineTrue(String name);
    Optional<Player> findByNameAndOnlineFalse(String name);
}