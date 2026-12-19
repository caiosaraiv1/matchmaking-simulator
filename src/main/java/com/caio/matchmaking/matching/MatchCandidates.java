package com.caio.matchmaking.matching;

import com.caio.matchmaking.queue.QueueTicket;

import java.util.List;

public record MatchCandidates(List<QueueTicket> tanks, List<QueueTicket> dps, List<QueueTicket> sups) {

    public MatchCandidates {
        if (tanks.size() != 2)
            throw new IllegalArgumentException("Expected 2 tanks, but received " + tanks.size());
        if (dps.size() != 4)
            throw new IllegalArgumentException("Expected 4 dps, but received " + dps.size());
        if (sups.size() != 4)
            throw new IllegalArgumentException("Expected 4 sups, but received " + sups.size());
        tanks = List.copyOf(tanks);
        dps = List.copyOf(dps);
        sups = List.copyOf(sups);
    }
}
