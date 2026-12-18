package com.caio.matchmaking.matching;

import com.caio.matchmaking.queue.QueueTicket;

import java.time.Duration;
import java.time.Instant;

public class SearchWindow {

    private static final int SR_INCREMENT = 50;
    private static final int BASE_WINDOW = 50;
    private static final int MAX_WINDOW = 500;
    private static final Duration INCREMENT_INTERVAL = Duration.ofSeconds(15);

    public static int windowFor(QueueTicket ticket, Instant now) {
        Instant queuedAt = ticket.getQueuedAt();

        Duration timeWaiting = Duration.between(queuedAt, now);

        long increments = timeWaiting.toSeconds() / INCREMENT_INTERVAL.toSeconds();

        int window = BASE_WINDOW + ( (int)increments * SR_INCREMENT );

        return Math.min(window, MAX_WINDOW);
    }

    public static boolean isCompatible(QueueTicket a, QueueTicket b, Instant now) {
        SrRange rangeA = SrRange.around(a.getSr(), windowFor(a, now));
        SrRange rangeB = SrRange.around(b.getSr(), windowFor(b, now));

        return rangeA.contains(b.getSr()) && rangeB.contains(a.getSr());
    }
}
