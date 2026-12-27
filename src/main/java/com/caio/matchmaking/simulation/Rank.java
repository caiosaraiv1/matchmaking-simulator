package com.caio.matchmaking.simulation;

import java.util.Random;

public enum Rank {
    BRONZE(70, 1000),
    SILVER(200, 1500),
    GOLD(280, 2000),
    PLATINUM(160, 2500),
    EMERALD(130, 3000),
    DIAMOND(100, 3500),
    MASTER(40, 4000),
    GRANDMASTER(15, 4500),
    CHAMPION(5, 5000);

    private final int weight;
    private final int minimumSr;

    Rank(int weight, int minimumSr) {
        this.weight = weight;
        this.minimumSr = minimumSr;
    }

    public int randomSr(Random random) {
        int randomNum = random.nextInt(500);
        return randomNum + minimumSr;
    }
    
    public static Rank randomRank(Random random) {
        int randomNum = random.nextInt(1000);
        for (Rank rank : Rank.values()) {
            if (randomNum < rank.weight) {
                return rank;
            } else {
                randomNum -= rank.weight;
            }
        }
        throw new IllegalStateException("The weights do not add up to 1000.");
    }
}
