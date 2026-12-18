package com.caio.matchmaking.queue;

import com.caio.matchmaking.player.Player;
import com.caio.matchmaking.player.Role;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicBoolean;

public class QueueTicket {
    private final Player player;
    private final Role role;
    private final int sr;
    private final Instant queuedAt;
    private final AtomicBoolean chosen;

    public QueueTicket(Player player, Role role, Instant queuedAt) {
        this.player = player;
        this.role = role;
        this.sr = player.getSr();
        this.queuedAt = queuedAt;
        this.chosen = new AtomicBoolean(false);
    }

    public Player getPlayer() {
        return player;
    }

    public Role getRole() {
        return role;
    }

    public int getSr() {
        return sr;
    }

    public Instant getQueuedAt() {
        return queuedAt;
    }

    public boolean tryMarkAsChosen() {
        return chosen.compareAndSet(false, true);
    }

    public void markAsNotChosen() {
        this.chosen.set(false);
    }

    public boolean isChosen() {
        return chosen.get();
    }
}
