package com.caio.matchmaking.matching;

import com.caio.matchmaking.queue.QueueTicket;
import com.caio.matchmaking.player.Role;

import java.util.List;
import java.util.stream.Stream;

public record Team(QueueTicket tank, List<QueueTicket> dps, List<QueueTicket> sups) {

    public Team {
        if (tank == null)
            throw new IllegalArgumentException("Expected a tank, but received null");
        if (dps.size() != 2)
            throw new IllegalArgumentException("Expected 2 dps, but received " + dps.size());
        if (sups.size() != 2)
            throw new IllegalArgumentException("Expected 2 sups, but received " + sups.size());

        if (tank.getRole() != Role.TANK)
            throw new IllegalArgumentException("Tank slot received a " + tank.getRole());
        if (!dps.stream().allMatch(t -> t.getRole() == Role.DAMAGE))
            throw new IllegalArgumentException("DPS slot received a non-DPS ticket");
        if (!sups.stream().allMatch(t -> t.getRole() == Role.SUPPORT))
            throw new IllegalArgumentException("Support slot received a non-support ticket");

        dps = List.copyOf(dps);
        sups = List.copyOf(sups);
    }

    public int totalSr() {
        int srSum = Stream.concat(dps.stream(), sups.stream())
                .mapToInt(QueueTicket::getSr)
                .sum();

        return srSum + tank.getSr();
    }
}
