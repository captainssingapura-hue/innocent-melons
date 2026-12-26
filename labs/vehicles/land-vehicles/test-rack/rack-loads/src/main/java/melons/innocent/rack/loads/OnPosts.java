package melons.innocent.rack.loads;

import melons.innocent.extended.travel.Lifted;
import melons.innocent.extended.travel.Solved;
import melons.innocent.extended.travel.Springing;
import melons.innocent.rack.spec.Heights;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * How a vehicle rests on the rack with its posts anywhere, free or its frame held: where its body and each of its
 * wheels come to so that everything on each of them balances. A tyre pushes up as it is squeezed and never pulls; a
 * spring pushes as it says ({@link Springing}); and as the body leans, its weight goes to the low side.
 *
 * <p>Its frame is taken as stiff, its tyres as free to slide across their pans, its leaning as small, and its dampers
 * as doing nothing, since nothing moves.
 *
 * @param vehicle the vehicle
 */
public record OnPosts(Weighed vehicle) {

    /** The body is found by how high it is and, a metre from its middle, how much higher: its lean and its pitch. */
    private static final int BODY = 3;
    private static final double METRE = 100;
    /** Weighed in so many newtons at a time, so that what is looked for and what is balanced are about as big. */
    private static final double SCALE = 1e5;
    /** How far the posts go, and how much is loaded, between one balance found and the next. */
    private static final double STEP = 0.5;
    private static final double LOADED = 50;

    /** An axle with its springs. */
    private record Sprung(Axle axle, Springing springs) {
    }

    /** The vehicle on its way from standing level and empty: its posts this far up and this much on it. */
    private record Way(List<Sprung> axles, Heights heights, Weighed.Cargo cargo, boolean held) {
    }

    /** With its posts at {@code heights}, its frame free to go where it goes. */
    public Resting free(final Heights heights) {
        return rested(heights, false);
    }

    /** The same, its frame held where it stands level and empty. */
    public Resting held(final Heights heights) {
        return rested(heights, true);
    }

    /** Followed there a little at a time, so that each balance is near the last. */
    private Resting rested(final Heights heights, final boolean held) {
        final List<Sprung> axles = vehicle.axles().stream().map(a -> new Sprung(a, a.springing())).toList();
        if (heights.left().size() != axles.size()) {
            throw new IllegalArgumentException("a post for every wheel");
        }
        final double most = Stream.concat(heights.left().stream(), heights.right().stream()).mapToDouble(Math::abs)
                .max().orElseThrow();
        final int steps = (int) Math.max(1, Math.ceil(Math.max(most / STEP, vehicle.cargo().kilograms() / LOADED)));
        double[] found = new double[BODY + 2 * axles.size()];
        Way way = null;
        for (int k = 1; k <= steps; k++) {
            final Way now = part(axles, heights, held, (double) k / steps);
            found = new Solved(q -> off(now, q)).from(found);
            way = now;
        }
        return said(way, found);
    }

    /** {@code share} of the way. */
    private Way part(final List<Sprung> axles, final Heights heights, final boolean held, final double share) {
        final Weighed.Cargo all = vehicle.cargo();
        return new Way(axles, new Heights(heights.left().stream().map(h -> h * share).toList(),
                heights.right().stream().map(h -> h * share).toList()),
                new Weighed.Cargo(all.kilograms() * share, all.along(), all.high()), held);
    }

    /** How far from balanced the body is, up, across and along, and each wheel, the left and then the right. */
    private double[] off(final Way way, final double[] q) {
        final double[] off = new double[q.length];
        final double body = vehicle.body() * Axle.G;
        final double cargo = way.cargo().kilograms() * Axle.G;
        final double leaning = (body * vehicle.high() + cargo * way.cargo().high()) / METRE;
        off[0] = -body - cargo;
        off[1] = leaning * q[1];
        off[2] = leaning * q[2] - body * vehicle.middle() - cargo * way.cargo().along();
        final List<Lifted> lifted = IntStream.range(0, way.axles().size()).mapToObj(k -> lifted(way, q, k)).toList();
        final List<Springing.Pushed> air = vehicle.air().at(lifted);
        for (int k = 0; k < way.axles().size(); k++) {
            final Sprung one = way.axles().get(k);
            final Axle axle = one.axle();
            final Springing.Pushed own = one.springs().at(lifted.get(k).left(), lifted.get(k).right());
            final Springing.Pushed pushed = new Springing.Pushed(own.left() + air.get(k).left(),
                    own.right() + air.get(k).right());
            off[0] += pushed.left() + pushed.right();
            off[1] += (pushed.right() - pushed.left()) * axle.out();
            off[2] += (pushed.right() + pushed.left()) * axle.along();
            off[BODY + 2 * k] = tyre(way, q, k, false) - pushed.left() - axle.unsprung() * Axle.G;
            off[BODY + 2 * k + 1] = tyre(way, q, k, true) - pushed.right() - axle.unsprung() * Axle.G;
        }
        off[1] /= METRE;
        off[2] /= METRE;
        for (int k = 0; k < off.length; k++) {
            off[k] = way.held() && k < BODY ? q[k] : off[k] / SCALE;
        }
        return off;
    }

    private Lifted lifted(final Way way, final double[] q, final int k) {
        final Axle axle = way.axles().get(k).axle();
        return new Lifted(travel(q, k, axle, false), travel(q, k, axle, true));
    }

    /** How far up a wheel is against the body. */
    private double travel(final double[] q, final int k, final Axle axle, final boolean right) {
        final double body = q[0] + (right ? 1 : -1) * q[1] * axle.out() / METRE + q[2] * axle.along() / METRE;
        return q[wheel(k, right)] - body;
    }

    /** How hard a wheel's tyre pushes it up, in newtons. */
    private double tyre(final Way way, final double[] q, final int k, final boolean right) {
        final Axle axle = way.axles().get(k).axle();
        final double post = (right ? way.heights().right() : way.heights().left()).get(k);
        return Math.max(0, axle.carries() * Axle.G + axle.tyre() * (post - q[wheel(k, right)]));
    }

    private int wheel(final int k, final boolean right) {
        return BODY + 2 * k + (right ? 1 : 0);
    }

    private Resting said(final Way way, final double[] q) {
        final List<Resting.Wheel> left = new ArrayList<>();
        final List<Resting.Wheel> right = new ArrayList<>();
        double posts = 0;
        for (int k = 0; k < way.axles().size(); k++) {
            final Axle axle = way.axles().get(k).axle();
            left.add(new Resting.Wheel(tyre(way, q, k, false) / Axle.G, travel(q, k, axle, false)));
            right.add(new Resting.Wheel(tyre(way, q, k, true) / Axle.G, travel(q, k, axle, true)));
            posts += left.getLast().load() + right.getLast().load();
        }
        return new Resting(q[0], Math.toDegrees(Math.atan(q[1] / METRE)), Math.toDegrees(Math.atan(q[2] / METRE)),
                left, right, way.held() ? vehicle.kilograms() - posts : 0);
    }
}
