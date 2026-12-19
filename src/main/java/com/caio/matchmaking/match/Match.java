package com.caio.matchmaking.match;

import java.time.Instant;
import java.util.UUID;
import com.caio.matchmaking.matching.TeamPair;

public record Match(UUID id, TeamPair teams, Instant createdAt) {
    public static Match create(TeamPair teams, Instant now) {
        return new Match(UUID.randomUUID(), teams, now);
    }
}
