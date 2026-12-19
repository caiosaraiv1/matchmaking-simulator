package com.caio.matchmaking.queue;

import com.caio.matchmaking.player.Role;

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

    public Optional<QueueTicket> anchor() {
        return queues.values().stream()
                // Para cada fila `q`, extrai no máximo 1 candidato e achata tudo num único Stream<QueueTicket>.
                .flatMap(q -> q.stream()
                        // Ignora tickets que já foram consumidos/alocados.
                        .filter(t -> !t.isChosen())
                        // Pega o primeiro disponível dessa fila (Optional<QueueTicket>).
                        .findFirst()
                        // Java 9+: converte Optional em Stream de 0 ou 1 elemento (evita ifPresent/filter manual).
                        .stream())
                // Compara os candidatos pelo timestamp de entrada na fila e pega o menor (mais antigo).
                .min(Comparator.comparing(QueueTicket::getQueuedAt));
    }
}
