package com.caio.matchmaking.simulation;

import java.time.Instant;
import java.time.InstantSource;

public class AcceleratedClock implements InstantSource {
    private final Instant startInstant;
    private final long startNanos;
    private final int speed;

    public AcceleratedClock(int speed) {
        this.startInstant = Instant.now();
        this.startNanos = System.nanoTime();
        this.speed = speed;
    }

    @Override
    public Instant instant() {
        return startInstant.plusNanos((System.nanoTime() - startNanos) * speed);
    }
}
