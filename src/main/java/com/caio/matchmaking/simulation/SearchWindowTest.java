package com.caio.matchmaking.simulation;

import com.caio.matchmaking.matching.SearchWindow;
import com.caio.matchmaking.player.Player;
import com.caio.matchmaking.player.Role;
import com.caio.matchmaking.queue.QueueTicket;

import java.time.Instant;

public class SearchWindowTest {

    private static final Instant NOW = Instant.now();

    public static void main(String[] args) {
        // windowFor
        check("janela 0s", 50, SearchWindow.windowFor(ticket(2500, 0), NOW));
        check("janela 14s", 50, SearchWindow.windowFor(ticket(2500, 14), NOW));
        check("janela 15s", 100, SearchWindow.windowFor(ticket(2500, 15), NOW));
        check("janela 1min", 250, SearchWindow.windowFor(ticket(2500, 60), NOW));
        check("janela 2min", 450, SearchWindow.windowFor(ticket(2500, 120), NOW));
        check("janela 5min (teto)", 500, SearchWindow.windowFor(ticket(2500, 300), NOW));

        // isCompatible
        check("A 2min x B recém-chegado, diff 300", false,
                SearchWindow.isCompatible(ticket(2500, 120), ticket(2800, 0), NOW));
        check("A 2min x B 2min, diff 300", true,
                SearchWindow.isCompatible(ticket(2500, 120), ticket(2800, 120), NOW));
        check("borda: diff 50, recém-chegados", true,
                SearchWindow.isCompatible(ticket(2500, 0), ticket(2550, 0), NOW));
        check("borda: diff 51, recém-chegados", false,
                SearchWindow.isCompatible(ticket(2500, 0), ticket(2551, 0), NOW));
    }

    private static QueueTicket ticket(int sr, long secondsWaiting) {
        Player player = new Player(1, sr);
        return new QueueTicket(player, Role.SUPPORT, NOW.minusSeconds(secondsWaiting));
    }

    private static void check(String name, Object expected, Object actual) {
        String status = expected.equals(actual) ? "OK  " : "FAIL";
        System.out.printf("[%s] %s → esperado %s, veio %s%n", status, name, expected, actual);
    }
}