package com.caio.matchmaking.matching;

public record SrRange(int floor, int roof) {

    public static SrRange around(int sr, int radius) {
        return new SrRange(sr - radius, sr + radius);
    }

    public boolean contains(int sr) {
        return sr >= floor && sr <= roof;
    }
}
