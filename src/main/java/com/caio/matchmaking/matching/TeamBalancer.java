package com.caio.matchmaking.matching;

import com.caio.matchmaking.queue.QueueTicket;

import java.util.ArrayList;
import java.util.List;

public class TeamBalancer {

    public record RoleSplit(List<QueueTicket> sideA, List<QueueTicket> sideB) {}

    public TeamPair balance(MatchCandidates candidates) {
        TeamPair best = null;

        QueueTicket tankA = candidates.tanks().get(0);
        QueueTicket tankB = candidates.tanks().get(1);

        List<RoleSplit> dpsSplits = possibleSplits(candidates.dps());
        List<RoleSplit> supSplits = possibleSplits(candidates.sups());

        for (RoleSplit dpsSplit : dpsSplits) {
            for (RoleSplit supSplit : supSplits) {
                Team teamA = new Team(tankA, dpsSplit.sideA(), supSplit.sideA());
                Team teamB = new Team(tankB, dpsSplit.sideB(), supSplit.sideB());

                TeamPair candidate = new TeamPair(teamA, teamB);
                if (best == null || candidate.srDiff() < best.srDiff()) {
                    best = candidate;
                }
            }
        }

        return best;
    }

    private List<RoleSplit> possibleSplits(List<QueueTicket> tickets) {
        List<RoleSplit> splits = new ArrayList<>();
        int n = tickets.size();

        for (int i = 0; i < n - 1; i++) {
            for (int j = i + 1; j < n; j++) {
                List<QueueTicket> sideA = new ArrayList<>();
                List<QueueTicket> sideB = new ArrayList<>();

                sideA.add(tickets.get(i));
                sideA.add(tickets.get(j));

                for (int k = 0; k < n; k++) {
                    if (k != i && k != j) {
                        sideB.add(tickets.get(k));
                    }
                }

                splits.add(new RoleSplit(sideA, sideB));
            }
        }

        return splits;
    }
}
