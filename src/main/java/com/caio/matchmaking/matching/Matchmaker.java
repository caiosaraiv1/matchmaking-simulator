package com.caio.matchmaking.matching;

import com.caio.matchmaking.match.Match;
import com.caio.matchmaking.player.Role;
import com.caio.matchmaking.queue.MatchmakingQueue;
import com.caio.matchmaking.queue.QueueTicket;

import java.time.Instant;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class Matchmaker implements Runnable {
    private final MatchmakingQueue matchmakingQueue;
    private final TeamBalancer teamBalancer;
    private final Consumer<Match> onMatch;
    private static final Map<Role, Integer> REQUIRED  = Map.of(
            Role.TANK, 2,
            Role.DAMAGE, 4,
            Role.SUPPORT, 4
    );
    private static final int IDLE_SLEEP_MS = 10;
    private final InstantSource clock;

    public Matchmaker(MatchmakingQueue matchmakingQueue, TeamBalancer teamBalancer, Consumer<Match> onMatch, InstantSource clock) {
        this.matchmakingQueue = matchmakingQueue;
        this.teamBalancer = teamBalancer;
        this.onMatch = onMatch;
        this.clock = clock;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                if (tryRound()) continue;
            } catch (RuntimeException e) {
                System.err.println("Erro na rodada: " + e);
            }

            try {
                Thread.sleep(IDLE_SLEEP_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public boolean tryRound() {
        Instant now = clock.instant();
        List<QueueTicket> anchors = matchmakingQueue.anchorCandidates();

        for (QueueTicket anchor : anchors) {
            if (anchor.tryMarkAsChosen()) {
                Optional<Match> match = tryBuildMatch(now, anchor);
                if (match.isPresent()) {
                    onMatch.accept(match.get());
                    return true;
                }
            }
        }

        return false;
    }

    public Optional<Match> tryBuildMatch(Instant now, QueueTicket anchor) {
        List<QueueTicket> selected = new ArrayList<>();
        selected.add(anchor);

        Map<Role, Integer> missing = new EnumMap<>(REQUIRED);
        missing.put(anchor.getRole(), missing.get(anchor.getRole()) - 1);

        boolean success = false;

        try {
            for (Role role : missing.keySet()) {
                List<QueueTicket> candidates = matchmakingQueue.candidatesByRole(role);

                for (QueueTicket candidate : candidates) {
                    if (missing.get(role) == 0) break;

                    boolean fitsEveryone = selected.stream()
                            .allMatch(s -> SearchWindow.isCompatible(s, candidate, now));

                    if (!fitsEveryone) continue;

                    if (candidate.tryMarkAsChosen()) {
                        selected.add(candidate);
                        missing.put(candidate.getRole(), missing.get(candidate.getRole()) - 1);
                    }
                }
            }

            boolean matchIsFull = missing.values().stream()
                    .allMatch(m -> m == 0);

            if (!matchIsFull) {
                return Optional.empty();
            }

            Map<Role, List<QueueTicket>> byRole = selected.stream()
                    .collect(Collectors.groupingBy(QueueTicket::getRole));

            MatchCandidates candidates =
                    new MatchCandidates(byRole.get(Role.TANK), byRole.get(Role.DAMAGE), byRole.get(Role.SUPPORT));

            TeamPair teams = teamBalancer.balance(candidates);

            Match match = Match.create(teams, now);

            selected.forEach(matchmakingQueue::removeTicket);

            success = true;

            return Optional.of(match);

        } finally {
            if (!success) {
                selected.forEach(QueueTicket::markAsNotChosen);
            }
        }
    }
}
