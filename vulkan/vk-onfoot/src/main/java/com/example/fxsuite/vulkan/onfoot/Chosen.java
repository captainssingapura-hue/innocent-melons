package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.bench.Afoot;
import com.example.fxsuite.vulkan.bench.Roamer;

/**
 * Which figure a walk has: the core's walker, or the old engine's avatar. A walk says which is usual for its place,
 * and a run may say otherwise by {@code -Dbench.avatar=core} or {@code -Dbench.avatar=old}. A place is walked by
 * the core once what is in the way there is boxes the core can be handed; until then its usual figure is the old
 * one, and the core's can still be asked for, to see how far it gets.
 *
 * @param usual which the walk has unless the run says: {@code core} or {@code old}
 */
public record Chosen(String usual) {

    /** Whether the walk's figure is the old engine's avatar. */
    public boolean old() {
        return "old".equals(System.getProperty("bench.avatar", usual));
    }

    /** What moves the walk's figure, in a place of boxes on level ground. */
    public Roamer roamer() {
        return old() ? new Afoot() : new ByTheCore();
    }
}
