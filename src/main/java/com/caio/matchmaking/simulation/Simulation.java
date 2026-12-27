package com.caio.matchmaking.simulation;

import com.caio.matchmaking.match.Match;
import com.caio.matchmaking.matching.Matchmaker;
import com.caio.matchmaking.matching.Team;
import com.caio.matchmaking.matching.TeamBalancer;
import com.caio.matchmaking.player.Player;
import com.caio.matchmaking.player.Role;
import com.caio.matchmaking.queue.MatchmakingQueue;
import com.caio.matchmaking.queue.QueueTicket;

import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;

public class Simulation {

    private static final int EXPECTED_MATCHES = 100;
    private static final int MATCHMAKERS = 4;
    private static final int SR = 2500;
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    public static void main(String[] args) throws InterruptedException {
        InstantSource clock = InstantSource.system();

        // 1. Fila com jogadores suficientes para exatamente 100 partidas
        MatchmakingQueue queue = new MatchmakingQueue();
        List<QueueTicket> tickets = createTickets(clock);
        tickets.forEach(queue::enqueue);



        // 2. Várias threads escrevem aqui, então precisa ser thread-safe
        Queue<Match> matches = new ConcurrentLinkedQueue<>();

        // 3. Cria e inicia os matchmakers
        TeamBalancer balancer = new TeamBalancer();
        List<Thread> threads = new ArrayList<>();
        long start = System.nanoTime();
        for (int i = 1; i <= MATCHMAKERS; i++) {
            Thread thread = new Thread(
                    new Matchmaker(queue, balancer, matches::add, clock), "matchmaker-" + i);
            threads.add(thread);
            thread.start();
        }

        // 4. Espera as partidas, com limite de tempo
        long deadline = start + TIMEOUT.toNanos();
        while (matches.size() < EXPECTED_MATCHES && System.nanoTime() < deadline) {
            Thread.sleep(5);
        }
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        // 5. Pede para todas pararem e só depois espera cada uma
        threads.forEach(Thread::interrupt);
        for (Thread thread : threads) thread.join();

        // 6. Confere
        List<Integer> playerIds = playerIdsIn(matches);
        Set<Integer> distinctIds = new HashSet<>(playerIds);
        tickets.forEach(QueueTicket::markAsNotChosen); // revela quem ficou preso na fila

        System.out.printf("Tempo: %d ms com %d threads%n", elapsedMs, MATCHMAKERS);
        check("partidas criadas", EXPECTED_MATCHES, matches.size());
        check("jogadores distintos", tickets.size(), distinctIds.size());
        check("jogadores repetidos", 0, playerIds.size() - distinctIds.size());
        check("sobraram na fila", 0, queue.anchorCandidates().size());
    }

    private static List<QueueTicket> createTickets(InstantSource clock) {
        List<QueueTicket> tickets = new ArrayList<>();
        addTickets(tickets, Role.TANK, EXPECTED_MATCHES * 2, clock);
        addTickets(tickets, Role.DAMAGE, EXPECTED_MATCHES * 4, clock);
        addTickets(tickets, Role.SUPPORT, EXPECTED_MATCHES * 4, clock);
        return tickets;
    }

    private static void addTickets(List<QueueTicket> tickets, Role role, int amount, InstantSource clock) {
        for (int i = 0; i < amount; i++) {
            Player player = new Player(tickets.size() + 1, SR);
            tickets.add(new QueueTicket(player, role, clock.instant()));
        }
    }

    private static List<Integer> playerIdsIn(Queue<Match> matches) {
        List<Integer> ids = new ArrayList<>();
        for (Match match : matches) {
            for (Team team : List.of(match.teams().a(), match.teams().b())) {
                ids.add(team.tank().getPlayer().getId());
                team.dps().forEach(t -> ids.add(t.getPlayer().getId()));
                team.sups().forEach(t -> ids.add(t.getPlayer().getId()));
            }
        }
        return ids;
    }

    private static void check(String name, Object expected, Object actual) {
        String status = expected.equals(actual) ? "OK  " : "FAIL";
        System.out.printf("[%s] %s → esperado %s, veio %s%n", status, name, expected, actual);
    }
}