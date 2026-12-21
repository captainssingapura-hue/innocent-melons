package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;

import java.util.List;
import java.util.function.BiPredicate;

/**
 * Proposes a bridge for something over a land, to be written down: its spans as long as suits how high it goes over the
 * land, each pier as far down as it needs to go to stand in that, and the land dug away from its deck just as far out
 * as it has to be. It is a proposal; the specification is what is written, and nobody asks this again.
 *
 * @param name     what the bridge is to be called
 * @param supports what it is to support
 * @param under    the underside of each of those, in centimetres and over the sea
 * @param land     the land as it lies
 * @param datum    how high over the sea the land's height of nothing is, in centimetres
 * @param taken    what its piers are to keep off
 */
public record ProposedBridge(String name, List<Part> supports, List<Strip> under, Relief land, double datum,
                             Taken taken) {

    private static final double METRE = 100;
    /** How thick its slab is; and how wide its girder, for spans up to so long and for longer. */
    private static final double SLAB = 0.3;
    private static final double SHORT = 40;
    private static final double NARROW = 3;
    private static final double BROAD = 4.5;
    /** How far into the land a pier goes: so far, or as much of how high it is. */
    private static final double INTO = 3;
    private static final double OF_HIGH = 0.05;
    /** One higher than this goes out to its foot, so far for each metre. */
    private static final double UPRIGHT = 30;
    private static final double SPREAD = 0.0125;
    /** How steep the land is dug away, gentle before steep: as much up as out, or rock, or a wall; and how far out. */
    private static final List<Tried.Lean> LEANS = List.of(new Tried.Lean(1, 25), new Tried.Lean(2, 25), new Tried
            .Lean(4, 40));
    /** How far past the land that goes, in centimetres. */
    private static final double PAST = 30;
    private static final double STEP = 0.5;
    private static final Sides.Side LEAST = new Sides.Side(1, STEP);
    /** How often a pier's foot is looked for. */
    private static final int AGAIN = 4;
    private static final double QUARTER = 0.25;

    /** One with nothing else near it. */
    public ProposedBridge(final String name, final List<Part> supports, final List<Strip> under, final Relief land,
                          final double datum) {
        this(name, supports, under, land, datum, spot -> false);
    }

    public Bridge found() {
        final Strip bed = new Bed(bridge(new Bridge.Girder(NARROW, 1), List.of(), LEAST), under).strip();
        final double length = bed.along().getLast() / METRE;
        final Spans spans = new Spans(length, along -> over(bed, along));
        final List<Spans.Place> places = spans.places(free(bed));
        final double longest = places.stream().mapToDouble(Spans.Place::span).max().orElse(0);
        final Bridge.Girder girder = new Bridge.Girder(longest > SHORT ? BROAD : NARROW, spans.deeps(places));
        final List<Bridge.Pier> piers = places.stream().map(place -> pier(girder, place, bed)).toList();
        for (final Tried.Lean lean : LEANS) {
            for (double out = STEP; out <= lean.furthest(); out += STEP) {
                final Bridge one = bridge(girder, piers, new Sides.Side(lean.steep(), out));
                if (new Rim(land, datum).clear(new Built(one, bed).cleared(), 1) >= PAST) {
                    return one;
                }
            }
        }
        throw new IllegalStateException("however steep, the land beside " + name + " cannot be dug away");
    }

    /** Whether a pier so far along it, and so thick, is clear of what there is under it, and beside. */
    private BiPredicate<Double, Double> free(final Strip bed) {
        final Built bare = new Built(bridge(new Bridge.Girder(BROAD, 1), List.of(), LEAST), bed);
        return (along, thick) -> {
            final List<Spot> corners = bare.pier(new Bridge.Pier(along, BROAD, thick, SLAB + 2, 0)).top().corners();
            final Spot one = corners.get(1).minus(corners.get(0));
            final Spot other = corners.get(3).minus(corners.get(0));
            for (double a = 0; a <= 1; a += QUARTER) {
                for (double b = 0; b <= 1; b += QUARTER) {
                    if (taken.at(corners.get(0).plus(one.times(a)).plus(other.times(b)))) {
                        return false;
                    }
                }
            }
            return true;
        };
    }

    private Bridge bridge(final Bridge.Girder girder, final List<Bridge.Pier> piers,
                          final Sides.Side clears) {
        return new Bridge(name, supports, SLAB, girder, piers, clears);
    }

    /** How high over the land the middle of the bridge's surface is, so far along it, in metres. */
    private double over(final Strip bed, final double along) {
        return new Rim(land, datum).over(bed.leftAt(along * METRE).plus(bed.rightAt(along * METRE)).times(0.5)) / METRE;
    }

    /** A pier that stands in the land there: the further down it goes the wider its foot, so it is looked for again. */
    private Bridge.Pier pier(final Bridge.Girder girder, final Spans.Place place, final Strip bed) {
        final Built bare = new Built(bridge(girder, List.of(), LEAST), bed);
        final double spread = over(bed, place.along()) > UPRIGHT ? SPREAD : 0;
        double down = Math.max(over(bed, place.along()), 0) + SLAB + girder.deepAt(place.along()) + 1;
        for (int again = 0; again < AGAIN; again++) {
            final double deep = deep(bare.pier(new Bridge.Pier(place.along(), girder.wide(), place.thick(), down,
                    spread)), bed, place.along());
            down = Math.ceil((deep + Math.max(INTO, deep * OF_HIGH)) / STEP) * STEP;
        }
        return new Bridge.Pier(place.along(), girder.wide(), place.thick(), down, spread);
    }

    /** How far under the bridge's surface the lowest of the land under a pier is, in metres. */
    private double deep(final Cast pier, final Strip bed, final double along) {
        final double up = bed.leftAt(along * METRE).plus(bed.rightAt(along * METRE)).times(0.5).up();
        double lowest = Double.POSITIVE_INFINITY;
        for (final Spot corner : pier.foot().corners()) {
            lowest = Math.min(lowest, land.made(corner.across(), corner.along()) + datum);
        }
        return (up - lowest) / METRE;
    }
}
