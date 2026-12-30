package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.ToDoubleFunction;

/**
 * A film's pieces, each cut to from the one before, the first at its beginning.
 *
 * @param all them, in the order they begin
 */
public record Cuts(List<Cut> all) {

    /** The shortest a piece is, in seconds. */
    public static final double SHORTEST = 0.2;
    private static final double METRE = 100;
    /** From how high what is under a tripod is looked for, in centimetres: over any land. */
    private static final double OVER = 2_000_000;

    public Cuts {
        all = List.copyOf(all);
        if (all.isEmpty() || all.getFirst().from() != 0) {
            throw new IllegalArgumentException("a film is seen from its beginning: " + all);
        }
        for (int at = 1; at < all.size(); at++) {
            if (!(all.get(at).from() > all.get(at - 1).from())) {
                throw new IllegalArgumentException("a film's pieces are in the order they begin: " + all);
            }
        }
    }

    /** Which of them it is {@code at} seconds on. */
    public int now(final double at) {
        int now = 0;
        while (now + 1 < all.size() && all.get(now + 1).from() <= at) {
            now++;
        }
        return now;
    }

    /** The {@code which}th made {@code other}, beginning when it did. */
    public Cuts with(final int which, final Cut other) {
        final List<Cut> made = new ArrayList<>(all);
        made.set(which, other.from(all.get(which).from()));
        return new Cuts(made);
    }

    /** Cut at {@code at} seconds, both halves seen as the whole was; the same, where a half would be too short. */
    public Cuts cut(final double at, final double end) {
        final int which = now(at);
        final double next = which + 1 < all.size() ? all.get(which + 1).from() : end;
        if (at - all.get(which).from() < SHORTEST || next - at < SHORTEST) {
            return this;
        }
        final List<Cut> made = new ArrayList<>(all);
        made.add(which + 1, all.get(which).from(at));
        return new Cuts(made);
    }

    /** With no {@code which}th: the one before it goes on, or the one after it begins the film. The last one stays. */
    public Cuts without(final int which) {
        if (all.size() == 1) {
            return this;
        }
        final List<Cut> made = new ArrayList<>(all);
        made.remove(which);
        made.set(0, made.getFirst().from(0));
        return new Cuts(made);
    }

    /** The {@code which}th begun at {@code at} seconds, or as near that as those beside it leave; not the first. */
    public Cuts moved(final int which, final double at, final double end) {
        if (which == 0) {
            return this;
        }
        final double least = all.get(which - 1).from() + SHORTEST;
        final double most = (which + 1 < all.size() ? all.get(which + 1).from() : end) - SHORTEST;
        final List<Cut> made = new ArrayList<>(all);
        made.set(which, all.get(which).from(Math.max(least, Math.min(most, at))));
        return new Cuts(made);
    }

    /** Each begun with a picture of a film of {@code rate} a second, and none in the middle of one. */
    public Cuts each(final double rate) {
        final List<Cut> made = new ArrayList<>();
        for (final Cut one : all) {
            final Cut begun = one.from(Math.round(one.from() * rate) / rate);
            if (!made.isEmpty() && made.getLast().from() >= begun.from()) {
                made.removeLast();
            }
            made.add(begun);
        }
        return new Cuts(made);
    }

    /** Whether any follows what the film is of or is flown, and so must know beforehand where that will be. */
    public boolean follow() {
        return all.stream().anyMatch(one -> one.by().follows() || one.by().flies());
    }

    /**
     * The shots they are, of what is {@code large} metres across, in a picture {@code shape} times as wide as high;
     * {@code under} saying how high whatever lies under a point is, in centimetres.
     */
    public Shots shots(final double large, final double shape, final ToDoubleFunction<Vec3> under) {
        final StringBuilder said = new StringBuilder("shots 1\n");
        for (final Cut one : all) {
            said.append(one.from()).append(' ').append(one.by().shot(one.lens().off(large / one.fills())));
            if (one.by() == Carrier.TRIPOD) {
                said.append(standing(one.stands(), under));
            }
            if (one.by().flies()) {
                said.append(flown(one.flying(), large));
            }
            // no nearer than with a lens that sees as the game does
            final double least = one.by().follows() ? Math.min(1, 1 / one.lens().further()) : 1;
            said.append(String.format(Locale.ROOT, " fov=%.4f stop=%.2f least=%.4f%n", one.lens().field(shape), one
                    .lens().stop(), least));
        }
        return new Shots(said.toString());
    }

    private String flown(final Flying how, final double large) {
        final StringBuilder said = new StringBuilder(String.format(Locale.ROOT, " round=%.2f up=%.2f real=%s"
                + " large=%.2f", how.round(), how.up(), how.real(), large));
        for (int mark = 0; mark < how.marks().size(); mark++) {
            final Waymark one = how.marks().get(mark);
            said.append(mark == 0 ? " marks=" : ";").append(one.at()).append(',').append(one.place().x()).append(',')
                    .append(one.place().y()).append(',').append(one.place().z());
        }
        return said.toString();
    }

    private String standing(final Vec3 at, final ToDoubleFunction<Vec3> under) {
        final double ground = under.applyAsDouble(new Vec3(at.x() * METRE, OVER, at.z() * METRE));
        return String.format(Locale.ROOT, " at=%.3f,%.3f,%.3f", at.x(), at.y() + (Double.isFinite(ground) ? ground
                / METRE : 0), at.z());
    }
}
