package com.example.fxsuite.vulkan.bench.film;

import java.util.List;

/** Ready-made ways a film is seen, for one to be made of a take without cutting it. */
public enum Angles {

    /** As whoever played it saw it. */
    PLAYED(Carrier.PLAYED),
    /** Slowly round it. */
    ROUND(Carrier.ROUND),
    /** Level with it, to its right. */
    BESIDE(Carrier.BESIDE),
    /** Looked back at from ahead of it. */
    AHEAD(Carrier.AHEAD),
    /** Flown along with it by a drone. */
    DRONE(Carrier.DRONE),
    /** Flown along with it by a helicopter. */
    HELICOPTER(Carrier.HELICOPTER),
    /** One after another of these, some seconds of each. */
    CHANGING(Carrier.PLAYED, Carrier.BESIDE, Carrier.ROUND, Carrier.AHEAD);

    private final List<Carrier> carriers;

    Angles(final Carrier... carriers) {
        this.carriers = List.of(carriers);
    }

    /** What carries its camera, one after another. */
    List<Carrier> carriers() {
        return carriers;
    }

    /** What it is called. */
    @Override
    public String toString() {
        return carriers.size() == 1 ? carriers.getFirst().toString() : "Changing every few seconds";
    }
}
