package melons.innocent.testkit.playground;

import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.function.Function;

/**
 * One way to walk over something: what is to be walked over, the spots it goes by from where a figure starts to where
 * it has got over it, and how that should come out by the figure's own measures. Most go straight from one spot to
 * another; one round a spiral goes by as many as it takes.
 *
 * @param name      what it is called, its station's number first
 * @param pieces    what stands there; none, for a lane over another's pieces
 * @param by        where the figure's feet are set down, where it turns, and where it has got over it, in order
 * @param expecting how it should come out, for a figure of some measures
 */
public record Lane(String name, List<Piece> pieces, List<Spot> by, Function<Measures, Outcome> expecting) {

    /** How near its finish, to either side and in height, a figure has to pass it, in centimetres. */
    private static final double BESIDE = 200;
    private static final double HIGH = 100;

    public Lane {
        pieces = List.copyOf(pieces);
        by = List.copyOf(by);
        if (by.size() < 2) {
            throw new IllegalArgumentException(name + " goes from somewhere to somewhere else");
        }
    }

    /** A lane straight from {@code start} to {@code finish}. */
    public Lane(final String name, final List<Piece> pieces, final Spot start, final Spot finish,
                final Function<Measures, Outcome> expecting) {
        this(name, pieces, List.of(start, finish), expecting);
    }

    /** Where a figure's feet are set down. */
    public Spot start() {
        return by.getFirst();
    }

    /** Where it has got over it. */
    public Spot finish() {
        return by.getLast();
    }

    /** Which way it goes from the spot numbered {@code leg} to the next, in degrees. */
    public double heading(final int leg) {
        final Spot way = by.get(leg + 1).minus(by.get(leg));
        return Math.toDegrees(Math.atan2(way.across(), way.along()));
    }

    /** Which way a figure starts facing, in degrees. */
    public double yaw() {
        return heading(0);
    }

    /** Whether {@code feet} have gone by its finish, the way its last leg goes. */
    public boolean over(final Spot feet) {
        final double way = Math.toRadians(heading(by.size() - 2));
        final Spot from = feet.minus(finish());
        return from.across() * Math.sin(way) + from.along() * Math.cos(way) >= 0
                && Math.abs(from.across() * Math.cos(way) - from.along() * Math.sin(way)) <= BESIDE
                && Math.abs(from.up()) <= HIGH;
    }

    /** How far it is from its start to its finish by every spot between, in centimetres. */
    public double far() {
        double far = 0;
        for (int leg = 0; leg + 1 < by.size(); leg++) {
            far += by.get(leg + 1).minus(by.get(leg)).length();
        }
        return far;
    }

    /** The same pieces walked the other way, from its finish to its start, which is another lane. */
    public Lane back(final String called, final Function<Measures, Outcome> expected) {
        return new Lane(called, List.of(), by.reversed(), expected);
    }

    /** How it should come out for {@code who}, {@code size} of full size. */
    public Outcome expected(final Who who, final double size) {
        return expecting.apply(who.measures(size));
    }
}
