package com.caio.matchmaking.player;

public class Player {
    private final int id;
    private int sr;

    public Player(int id, int sr) {
        this.id = id;
        this.sr = sr;
    }

    public int getId() {
        return id;
    }

    public int getSr() {
        return sr;
    }

    public void setSr(int sr) {
        this.sr = sr;
    }
}
