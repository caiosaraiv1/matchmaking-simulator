package com.caio.matchmaking.queue;

import com.caio.matchmaking.player.Role;

import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentLinkedQueue;

public class MatchmakingQueue {
    private final EnumMap<Role, ConcurrentLinkedQueue<QueueTicket>> queues;

    public MatchmakingQueue() {
        this.queues = new EnumMap<>(Role.class);
        queues.put(Role.TANK, new ConcurrentLinkedQueue<>());
        queues.put(Role.DAMAGE, new ConcurrentLinkedQueue<>());
        queues.put(Role.SUPPORT, new ConcurrentLinkedQueue<>());
    }

    public void enqueue(QueueTicket ticket) {
        queues.get(ticket.getRole()).offer(ticket);
    }

    public void removeTicket(QueueTicket ticket) {
        queues.get(ticket.getRole()).remove(ticket);
    }

    public List<QueueTicket> candidatesByRole(Role role) {
        return queues.get(role).stream()
                .filter(t -> !t.isChosen())
                .toList();
    }

    public List<QueueTicket> anchorCandidates() {
        return queues.values().stream()
                // Achata todas as filas em um único Stream<QueueTicket>.
                .flatMap(Collection::stream)
                // Ignora tickets que já foram consumidos/alocados.
                .filter(t -> !t.isChosen())
                // Ordena pelo timestamp de entrada na fila (do mais antigo para o mais recente).
                .sorted(Comparator.comparing(QueueTicket::getQueuedAt))
                .toList();
    }
}
