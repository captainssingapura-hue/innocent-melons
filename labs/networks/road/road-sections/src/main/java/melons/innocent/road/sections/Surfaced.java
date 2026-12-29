package melons.innocent.road.sections;

import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The top of a section with two ends, worked out run by run: told so far along the edge it is told by and so far in
 * from that, or by a place on the map. Where one run goes on from another it is the same from either.
 */
final class Surfaced {

    /** So near its edge a place is on it, in centimetres. */
    private static final double HAIR = 1e-3;

    /**
     * A run of it.
     *
     * @param begins  how far along it begins
     * @param through the road there
     */
    private record Part(double begins, Through through) {
    }

    /**
     * As much of a run as goes round about a quarter of a turn at most, so that it comes by any place but once.
     *
     * @param part  the run
     * @param first the knot of it that this begins at
     * @param last  and the one it ends at
     * @param west  the least it reaches across the map, and so on round it
     */
    private record Once(Part part, int first, int last, double west, double east, double south, double north) {

        boolean near(final double x, final double z) {
            return x >= west && x <= east && z >= south && z <= north;
        }

        /** How far along the run one of its knots is. */
        double along(final int knot) {
            final Spine spine = part.through().spine();
            return spine.length() * knot / (spine.knots().size() - 1);
        }
    }

    private final List<Part> parts = new ArrayList<>();
    private final List<Once> onces = new ArrayList<>();
    private final double length;
    private final double first;
    private final double last;
    private final End out;

    Surfaced(final PlainSection spec) {
        this.first = spec.from().lanes().width();
        this.last = spec.lanes().width();
        final Side inward = spec.along() == Side.LEFT ? Side.RIGHT : Side.LEFT;
        final List<Run> runs = new Going(spec.from(), spec.line(), spec.along()).runs();
        if (runs.size() > 1 && first != last) {
            throw new IllegalArgumentException(spec.name() + " grows from " + first + " to " + last
                    + " wide, and may do nothing else on the way");
        }
        double begins = 0;
        End at = spec.from();
        for (final Run run : runs) {
            final Through through = new Through(at, run, inward);
            parts.add(new Part(begins, through));
            once(parts.getLast());
            at = through.end(spec.lanes());
            begins += run.length();
        }
        this.out = at;
        this.length = spec.line().length();
    }

    /** A run in pieces that each come by any place but once. */
    private void once(final Part part) {
        final Spine spine = part.through().spine();
        final int knots = spine.knots().size() - 1;
        int first = 0;
        for (int knot = 1; knot <= knots; knot++) {
            final double turned = Math.abs(spine.heading(spine.length() * knot / knots) - spine.heading(spine.length()
                    * first / knots));
            if (knot == knots || turned > Math.PI / 2) {
                onces.add(once(part, first, knot));
                first = knot;
            }
        }
    }

    private Once once(final Part part, final int first, final int last) {
        final Spine spine = part.through().spine();
        double west = Double.POSITIVE_INFINITY;
        double east = Double.NEGATIVE_INFINITY;
        double south = Double.POSITIVE_INFINITY;
        double north = Double.NEGATIVE_INFINITY;
        // no place of it is further from one of its knots than its width and half of how far apart they are
        final double about = Math.max(this.first, this.last) + HAIR + spine.length() / (spine.knots().size() - 1);
        for (final Spine.Spot knot : spine.knots().subList(first, last + 1)) {
            west = Math.min(west, knot.x() - about);
            east = Math.max(east, knot.x() + about);
            south = Math.min(south, knot.z() - about);
            north = Math.max(north, knot.z() + about);
        }
        return new Once(part, first, last, west, east, south, north);
    }

    /** The end it goes out by. */
    End out() {
        return out;
    }

    double length() {
        return length;
    }

    /** Whether it goes round by half a turn or more, whichever way and however often it turns the other. */
    boolean round() {
        double turned = 0;
        for (final Part part : parts) {
            final Spine spine = part.through().spine();
            turned += Math.abs(spine.heading(spine.length()) - spine.heading(0));
        }
        return turned >= Math.PI;
    }

    /** From the one where it begins to the other where it ends, gently at both. */
    double between(final double s, final double one, final double other) {
        final double t = Math.clamp(s / length, 0, 1);
        return one + (other - one) * (t * t * (3 - 2 * t));
    }

    /** The run that a place along it is of: of two that meet there, the one that begins. */
    private Part at(final double s) {
        int least = 0;
        int most = parts.size() - 1;
        while (least < most) {
            final int middle = (least + most + 1) / 2;
            if (parts.get(middle).begins() <= s) {
                least = middle;
            } else {
                most = middle - 1;
            }
        }
        return parts.get(least);
    }

    /** Where on the map it is, so far along and in. */
    Spine.Spot spot(final double s, final double in) {
        final Part part = at(s);
        return part.through().spine().at(s - part.begins(), in);
    }

    /** How high it is there. */
    double high(final double s, final double in) {
        final Part part = at(s);
        return part.through().high(s - part.begins(), in);
    }

    /**
     * How it lies at a place on the map, about so far along it, as if it went on beyond its edges and its ends as it
     * does at them; nothing, where that is too far off for any place of it to be abreast.
     */
    Optional<Lies> lies(final double x, final double z, final double about) {
        int run = parts.indexOf(at(about));
        double s = about - parts.get(run).begins();
        for (int turn = 0; turn < parts.size(); turn++) {
            final Through through = parts.get(run).through();
            final Spine.Told told = through.spine().nearer(x, z, s);
            final int next = told.along() < -HAIR ? run - 1 : told.along() > through.spine().length() + HAIR ? run + 1
                    : run;
            if (next == run || next < 0 || next == parts.size()) {
                final Spine.Spot on = through.spine().at(told.along(), told.in());
                return StrictMath.hypot(on.x() - x, on.z() - z) < HAIR ? Optional.of(through.lies(told.along(), told
                        .in())) : Optional.empty();
            }
            s = next < run ? parts.get(next).through().spine().length() : 0;
            run = next;
        }
        return Optional.empty();
    }

    /** How high it is at a place on the map: once, or more often where it goes over itself. */
    List<Double> heights(final double x, final double z) {
        final List<Double> heights = new ArrayList<>();
        double before = Double.NEGATIVE_INFINITY;
        for (final Once once : onces) {
            if (once.near(x, z)) {
                final Part part = once.part();
                final Spine.Told told = part.through().spine().told(x, z, once.first(), once.last());
                final double s = part.begins() + told.along();
                if (told.along() >= once.along(once.first()) - HAIR && told.along() <= once.along(once.last()) + HAIR
                        && told.in() >= -HAIR && told.in() <= between(s, first, last) + HAIR && s - before > 2 * HAIR) {
                    heights.add(part.through().high(told.along(), told.in()));
                    // where two pieces meet it comes by once, and not twice
                    before = s;
                }
            }
        }
        return heights;
    }
}
