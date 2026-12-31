package com.example.fxsuite.vulkan.bench.film;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * How a flown camera goes: with what the film is of, from one side of it; or by places it is to be at, where there are
 * any.
 *
 * @param round from which side, in degrees: from behind it, its right a quarter round, ahead of it half round
 * @param up    from how far up, in degrees over the level
 * @param real  whether it can do no more than such a machine can
 * @param marks the places, in the order it is to be there
 */
public record Flying(double round, double up, boolean real, List<Waymark> marks) {

    /** Places nearer together than this are one, in seconds. */
    private static final double SAME = 0.25;
    private static final double ROUND = 40;
    private static final double UP = 14;

    public Flying {
        marks = marks.stream().sorted(Comparator.comparingDouble(Waymark::at)).toList();
    }

    /** From behind it and to its right, a little over it. */
    public Flying() {
        this(ROUND, UP, true, List.of());
    }

    public Flying round(final double degrees) {
        return new Flying(degrees, up, real, marks);
    }

    public Flying up(final double degrees) {
        return new Flying(round, degrees, real, marks);
    }

    public Flying real(final boolean kept) {
        return new Flying(round, up, kept, marks);
    }

    /** With {@code mark}, in place of one at the same moment if there is one. */
    public Flying with(final Waymark mark) {
        final List<Waymark> all = new ArrayList<>(marks);
        all.removeIf(one -> Math.abs(one.at() - mark.at()) < SAME);
        all.add(mark);
        return new Flying(round, up, real, all);
    }

    /** Without the {@code which}th of its places. */
    public Flying without(final int which) {
        final List<Waymark> all = new ArrayList<>(marks);
        all.remove(which);
        return new Flying(round, up, real, all);
    }

    /** With no places: with what the film is of again. */
    public Flying unmarked() {
        return new Flying(round, up, real, List.of());
    }
}
