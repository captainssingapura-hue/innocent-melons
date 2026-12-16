package melons.innocent.road.survey;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.standard.Rules;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * One road drawn through the pins it is pinned at: from each to the next by a bend one way and then the other, as it
 * was where it is to run where it did.
 */
final class Through {

    /** How near where it is to come a road is brought, a radian counting as much as a hundred metres. */
    private static final double MET = 0.01;
    /** How far on from one pin to the next a road may turn back, the likeliest first. */
    private static final List<Double> TURNS = List.of(0.5, 0.4, 0.6, 0.3, 0.7);

    private final Alignment was;
    private final List<Pin> pins;
    private final Optional<Pose> finish;
    private final Drawn drawn;
    private final double off;

    /**
     * {@code road}, which {@code was} there, others at {@code forks} along it, from where it {@code begins}, if that
     * is not at its first pin, and to where it is to {@code finish}, if that is not at its last.
     */
    Through(final Road road, final Alignment was, final Rules rules, final List<Double> forks, final List<Pin> pins,
            final Optional<Pose> begins, final Optional<Pose> finish) {
        this.was = was;
        this.pins = List.copyOf(pins);
        this.finish = finish;
        final List<Double> cuts = new ArrayList<>();
        for (int k = 0; k + 1 < pins.size(); k++) {
            final double from = pins.get(k).s();
            final double to = pins.get(k + 1).s();
            cuts.addAll(List.of(from, to));
            TURNS.forEach(turn -> cuts.add(from + turn * (to - from)));
        }
        this.drawn = new Drawn(road, rules, begins.orElseGet(() -> beside(was.start(), pins.getFirst())),
                cuts, forks);
        double left = 0;
        for (int k = 0; k + 1 < pins.size(); k++) {
            // what did not come quite to one pin is to come to the next
            if (left > MET || goes(k)) {
                left = gone(k);
            }
        }
        this.off = left;
    }

    Drawn drawn() {
        return drawn;
    }

    /** How far from where it is to finish it does. */
    double off() {
        return off;
    }

    /** Whether the road is to run elsewhere than it did anywhere from pin {@code k} to the next. */
    private boolean goes(final int k) {
        return !pins.get(k).still() || !pins.get(k + 1).still();
    }

    /** Gone over from pin {@code k} to the next: how far from there it comes. */
    private double gone(final int k) {
        final Pin to = pins.get(k + 1);
        final double from = pins.get(k).s();
        // where it goes on as it was, it is to be there once nothing of how it came shows any more
        final boolean on = to.still() && k + 2 < pins.size() && !goes(k + 1);
        final double at = on ? (to.s() + pins.get(k + 2).s()) / 2 : to.s();
        final Pose there = finish.filter(end -> k + 2 == pins.size()).orElseGet(() -> on ? was.at(at)
                : beside(was.at(at), to));
        final double[][] kept = drawn.kept();
        double left = Double.MAX_VALUE;
        double best = TURNS.getFirst();
        for (final double turn : TURNS) {
            if (left > MET) {
                final double now = closing(from, to.s(), turn).brought(at, there);
                best = now < left ? turn : best;
                left = Math.min(now, left);
                if (now > MET) {
                    drawn.back(kept);
                }
            }
        }
        if (left > MET) {
            closing(from, to.s(), best).brought(at, there);
        }
        return left;
    }

    /** The bringing of it over from one place to another, turning back {@code turn} of the way. */
    private Closing closing(final double from, final double to, final double turn) {
        final double middle = from + turn * (to - from);
        final List<Integer> first = within(from, middle);
        return new Closing(drawn, new Reach(drawn, first.getFirst()), first, within(middle, to));
    }

    private List<Integer> within(final double from, final double to) {
        return IntStream.range(0, drawn.pieces()).filter(k -> (drawn.begins(k) + drawn.ends(k)) / 2 > from
                && (drawn.begins(k) + drawn.ends(k)) / 2 < to).boxed().toList();
    }

    private Pose beside(final Pose at, final Pin pin) {
        final double heading = Math.toRadians(at.heading());
        return new Pose(at.x() - pin.by() * StrictMath.cos(heading), at.z() + pin.by() * StrictMath.sin(heading),
                at.up(), at.heading() - Math.toDegrees(StrictMath.atan(pin.slope())));
    }
}
