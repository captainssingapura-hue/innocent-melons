package com.example.fxsuite.vulkan.bench;

import java.util.List;
import java.util.function.Supplier;

/**
 * What whoever moves in a walk offers a console of itself, all in one place: what can be set of it or asked of it while
 * it goes, and what it reads just now. A vehicle's tyres, say, and to be set upright; its speed, its gear.
 *
 * @param dials what can be set, and what can be asked for: a dial that asks
 * @param reads what it reads now, line by line; asked from any thread
 */
public record Panel(List<Dial> dials, Supplier<List<String>> reads) {

    public Panel {
        dials = List.copyOf(dials);
    }

    /** One that offers nothing. */
    public Panel() {
        this(List.of(), List::of);
    }

    /** Whether there is nothing to set or to ask for. */
    public boolean empty() {
        return dials.isEmpty();
    }
}
