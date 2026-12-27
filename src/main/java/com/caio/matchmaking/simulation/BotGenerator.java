package com.caio.matchmaking.simulation;

import com.caio.matchmaking.player.Player;
import com.caio.matchmaking.player.Role;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BotGenerator {

    private final Random random;
    private static final int TANK_WEIGHT = 20;
    private static final int DPS_WEIGHT = 38;

    public BotGenerator(Random random) {
        this.random = random;
    }

    private Role randomRole() {
        int randomNum = random.nextInt(100);
        if (randomNum < TANK_WEIGHT) return Role.TANK;
        else if (randomNum < TANK_WEIGHT + DPS_WEIGHT) return Role.DAMAGE;
        else return Role.SUPPORT;
    }

    public List<Bot> generate(int botQuantity, Duration arrivalWindow) {
        List<Bot> bots = new ArrayList<>();

        for (int i = 1; i <= botQuantity; i++) {
            Rank rank = Rank.randomRank(random);
            int sr = rank.randomSr(random);
            Role role = randomRole();

            Player player = new Player(i, sr);

            long delayMs = random.nextLong(arrivalWindow.toMillis());
            Duration arrivalDelay = Duration.ofMillis(delayMs);

            Bot bot = new Bot(player, role, arrivalDelay);
            bots.add(bot);
        }

        return bots;
    }
}
