package com.caio.matchmaking.simulation;

import com.caio.matchmaking.player.Player;
import com.caio.matchmaking.player.Role;

import java.time.Duration;

public record Bot(Player player, Role role, Duration arrivalDelay) {
}
