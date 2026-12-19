package com.caio.matchmaking.matching;

import static java.lang.Math.abs;

public record TeamPair(Team a, Team b) {

    public int srDiff() {
        return abs(a.totalSr() - b.totalSr());
    }
}
