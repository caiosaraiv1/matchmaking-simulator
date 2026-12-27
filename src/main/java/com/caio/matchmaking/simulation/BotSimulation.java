package com.caio.matchmaking.simulation;

import com.caio.matchmaking.match.Match;
import com.caio.matchmaking.matching.Matchmaker;
import com.caio.matchmaking.matching.SearchWindow;
import com.caio.matchmaking.matching.Team;
import com.caio.matchmaking.matching.TeamBalancer;
import com.caio.matchmaking.player.Role;
import com.caio.matchmaking.queue.MatchmakingQueue;
import com.caio.matchmaking.queue.QueueTicket;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class BotSimulation {

    private static final int BOT_QUANTITY = 1000;
    private static final long SEED = 42L;
    private static final Duration ARRIVAL_WINDOW = Duration.ofMinutes(10);
    private static final int CLOCK_SPEED = 60;
    private static final int MATCHMAKER_COUNT = 4;
    private static final Duration DRAIN_WINDOW = Duration.ofMinutes(3);

    public static void main(String[] args) throws InterruptedException {
        // 1. Prepara os bots e inicia os matchmakers
        Random random = new Random(SEED);
        BotGenerator generator = new BotGenerator(random);
        List<Bot> bots = generator.generate(BOT_QUANTITY, ARRIVAL_WINDOW);

        AcceleratedClock clock = new AcceleratedClock(CLOCK_SPEED);
        MatchmakingQueue queue = new MatchmakingQueue();
        TeamBalancer teamBalancer = new TeamBalancer();
        ConcurrentLinkedQueue<Match> matches = new ConcurrentLinkedQueue<>();
        Consumer<Match> onMatch = matches::add;

        List<Thread> matchmakers = new ArrayList<>(MATCHMAKER_COUNT);
        for (int i = 0; i < MATCHMAKER_COUNT; i++) {
            Matchmaker matchmaker = new Matchmaker(queue, teamBalancer, onMatch, clock);
            Thread thread = Thread.ofPlatform()
                    .name("matchmaker-" + i)
                    .start(matchmaker);
            matchmakers.add(thread);
        }

        // 2. Uma virtual thread por bot; o try só termina quando todos entraram na fila
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (Bot bot : bots) {
                executor.submit(() -> enterQueue(bot, clock, queue));
            }
        }

        // 3. Dá tempo da janela dos últimos abrir e encerra os matchmakers
        try {
            clock.sleep(DRAIN_WINDOW);
        } finally {
            for (Thread thread : matchmakers) {
                thread.interrupt();
            }
            for (Thread thread : matchmakers) {
                thread.join();
            }
        }

        // 4. Confere e mostra os resultados
        report(matches, queue);
    }

    private static void enterQueue(Bot bot, AcceleratedClock clock, MatchmakingQueue queue) {
        try {
            clock.sleep(bot.arrivalDelay());
            QueueTicket ticket = new QueueTicket(bot.player(), bot.role(), clock.instant());
            queue.enqueue(ticket);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void report(Collection<Match> matches, MatchmakingQueue queue) {
        List<QueueTicket> matched = new ArrayList<>();
        Map<QueueTicket, Instant> matchedAt = new HashMap<>();
        for (Match match : matches) {
            for (QueueTicket ticket : ticketsOf(match)) {
                matched.add(ticket);
                matchedAt.put(ticket, match.createdAt());
            }
        }

        long distinctPlayers = matched.stream()
                .map(ticket -> ticket.getPlayer().getId())
                .distinct()
                .count();
        int waiting = queue.anchorCandidates().size();
        long incompatibleMatches = matches.stream()
                .filter(match -> !allCompatible(match))
                .count();

        // O que vale em qualquer execução
        check("jogadores repetidos", 0L, matched.size() - distinctPlayers);
        check("em partidas + na fila", BOT_QUANTITY, matched.size() + waiting);
        check("partidas com SR incompatível", 0L, incompatibleMatches);

        // O que varia de uma execução para outra
        System.out.printf("%nPartidas: %d%n", matches.size());
        System.out.printf("Espera média: %.1f s de jogo%n", averageWait(matched, matchedAt));
        for (Role role : Role.values()) {
            List<QueueTicket> ofRole = matched.stream()
                    .filter(ticket -> ticket.getRole() == role)
                    .toList();
            System.out.printf("  %-8s espera média %.1f s, sobraram %d%n",
                    role, averageWait(ofRole, matchedAt), queue.candidatesByRole(role).size());
        }
    }

    private static double averageWait(List<QueueTicket> tickets, Map<QueueTicket, Instant> matchedAt) {
        return tickets.stream()
                .mapToLong(t -> Duration.between(t.getQueuedAt(), matchedAt.get(t)).toMillis())
                .average()
                .orElse(0) / 1000;
    }

    private static boolean allCompatible(Match match) {
        List<QueueTicket> tickets = ticketsOf(match);
        for (int i = 0; i < tickets.size(); i++) {
            for (int j = i + 1; j < tickets.size(); j++) {
                if (!SearchWindow.isCompatible(tickets.get(i), tickets.get(j), match.createdAt())) {
                    return false;
                }
            }
        }
        return true;
    }

    private static List<QueueTicket> ticketsOf(Match match) {
        List<QueueTicket> tickets = new ArrayList<>();
        for (Team team : List.of(match.teams().a(), match.teams().b())) {
            tickets.add(team.tank());
            tickets.addAll(team.dps());
            tickets.addAll(team.sups());
        }
        return tickets;
    }

    private static void check(String name, Object expected, Object actual) {
        String status = expected.equals(actual) ? "OK  " : "FAIL";
        System.out.printf("[%s] %s → esperado %s, veio %s%n", status, name, expected, actual);
    }
}