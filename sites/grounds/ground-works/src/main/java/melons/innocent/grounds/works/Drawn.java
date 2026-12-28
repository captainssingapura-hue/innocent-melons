package melons.innocent.grounds.works;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.index.Index;
import melons.innocent.core.index.While;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** All that is drawn of what is laid along a base and faces upward, in the world: for who looks straight down on it. */
final class Drawn {

    /** How much upward a face faces at the least to be looked down on. */
    private static final double UPWARD = 0.3;

    /** A patch in the world and what it is of. */
    record Laid(String of, Patch patch, Cover cover) {

        /** The middle of the first of the two triangles it is drawn as. */
        Spot middle() {
            final List<Spot> corners = patch.corners();
            return corners.get(0).plus(corners.get(1)).plus(corners.get(2)).times(1.0 / 3);
        }
    }

    /** What is seen, looked straight down on: how high it is there, and what it is of. */
    record Seen(double high, Node of) {
    }

    private final List<Laid> all = new ArrayList<>();
    private final Index index = new Index();

    Drawn(final List<Stretch> stretches) {
        for (final Stretch one : stretches) {
            add(one.name(), one.banked());
            one.laid().forEach(on -> add(on.name(), on.body()));
        }
    }

    private void add(final String name, final Stretch.Body body) {
        for (final Sheet sheet : body.faces().sheets()) {
            for (final Patch patch : sheet.patches()) {
                if (patch.facings().stream().allMatch(facing -> facing.up() > UPWARD)) {
                    final Patch there = new Patch(patch.corners().stream().map(body.at()::plus).toList(), patch
                            .facings());
                    index.entered(String.valueOf(all.size()), there.corners().stream().map(corner -> new Bounds(corner,
                            corner)).reduce(Bounds::and).orElseThrow());
                    all.add(new Laid(name, there, sheet.cover()));
                }
            }
        }
    }

    List<Laid> all() {
        return all;
    }

    /** The highest that is seen over or under {@code spot}, between so far over it and so far under. */
    Optional<Seen> down(final Spot spot, final double over, final double under) {
        final Bounds line = new Bounds(spot.minus(new Spot(0, under, 0)), spot.plus(new Spot(0, over, 0)));
        final List<Seen> seen = new ArrayList<>();
        synchronized (index) {
            for (final String name : index.within(line, new While())) {
                final Laid one = all.get(Integer.parseInt(name));
                final List<Spot> corners = one.patch().corners();
                high(corners.get(0), corners.get(1), corners.get(2), spot).or(() -> high(corners.get(0), corners.get(2),
                        corners.get(3), spot)).filter(high -> high <= spot.up() + over && high >= spot.up() - under)
                        .ifPresent(high -> seen.add(new Seen(high, one.cover().material())));
            }
        }
        return seen.stream().max(Comparator.comparingDouble(Seen::high));
    }

    /** How high a triangle is over or under a spot; nothing, where it is beside it. */
    private Optional<Double> high(final Spot a, final Spot b, final Spot c, final Spot spot) {
        final double whole = twice(a, b, c);
        if (Math.abs(whole) < 1e-6) {
            return Optional.empty();
        }
        final double first = twice(spot, b, c) / whole;
        final double second = twice(a, spot, c) / whole;
        final double third = 1 - first - second;
        return first < 0 || second < 0 || third < 0 ? Optional.empty() : Optional.of(first * a.up() + second * b.up()
                + third * c.up());
    }

    private double twice(final Spot a, final Spot b, final Spot c) {
        return (b.across() - a.across()) * (c.along() - a.along()) - (b.along() - a.along()) * (c.across() - a
                .across());
    }
}
