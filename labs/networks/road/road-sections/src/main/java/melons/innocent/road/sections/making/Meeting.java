package melons.innocent.road.sections.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Mouth;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Streets that meet at a place, laid out as a junction: each street's two ways side by side, their mouths as far out as
 * the corners between the streets need. Part of making a specification.
 *
 * @param name    what the junction is called
 * @param x       where its middle is, across the map, in centimetres
 * @param z       and along it
 * @param up      how high that is
 * @param keeps   which side traffic keeps to
 * @param streets the streets that meet there
 */
public record Meeting(String name, double x, double z, double up, Side keeps, List<Street> streets) implements Scalar {

    /**
     * A street that comes to a junction, and goes no further by that name.
     *
     * @param name    what it is called
     * @param bearing which way it goes out from there, in degrees
     * @param in      what lies across its way in; nothing, if it only goes out
     * @param out     and across its way out
     * @param median  how far apart the two are, in centimetres
     * @param round   whether who comes in by it may go out by it, its two ways being roads well apart
     * @param climbs  how it rises going out, in percent
     * @param falls   how it falls across, to the right as one goes out, in percent
     * @param corner  how far round the corner is to the next street with the clock, in centimetres
     */
    public record Street(String name, double bearing, Optional<Lanes> in, Optional<Lanes> out, double median,
                         boolean round, double climbs, double falls, double corner) implements Scalar {

        public Street {
            if (in.isEmpty() && out.isEmpty()) {
                throw new IllegalArgumentException(name + " goes one way at least");
            }
        }

        /** One of two ways side by side, that nobody turns back in. */
        public Street(final String name, final double bearing, final Lanes in, final Lanes out, final double median,
                      final double climbs, final double falls, final double corner) {
            this(name, bearing, Optional.of(in), Optional.of(out), median, false, climbs, falls, corner);
        }

        /** How far from its middle its edge is, on the right as one goes out, or on the left. */
        double half(final boolean right, final Side keeps) {
            return in.isPresent() && out.isPresent() ? near() + (right == (keeps == Side.RIGHT) ? out : in)
                    .orElseThrow().width() : -near();
        }

        /** How far from its middle its ways begin: if it has only one, that lies across its middle. */
        double near() {
            return in.isPresent() && out.isPresent() ? median / 2 : -in.or(() -> out).orElseThrow().width() / 2;
        }
    }

    private static final double PERCENT = 100;
    private static final double ROUND = 360;
    /** Streets that go on from each other within so many degrees have no corner between them. */
    private static final double STRAIGHT = 176;
    /** How far from the middle a mouth is, at the least, in centimetres. */
    private static final double LEAST = 1_200;
    private static final double SQUARE = 1_000;
    /** How far an island between two ways well apart is from the middle, for who comes straight on to get by it. */
    private static final double ISLAND = 1_600;

    public Meeting {
        streets = streets.stream().sorted(Comparator.comparingDouble((Street street) -> Math.floorMod((long) (street
                .bearing() * 1e6), (long) (ROUND * 1e6)))).toList();
    }

    /** The junction, the two ways of each street that {@code leading} names as from and to leading through it. */
    public JunctionSection laid(final List<String> leading) {
        final List<Mouth> mouths = new ArrayList<>();
        for (int k = 0; k < streets.size(); k++) {
            final Street street = streets.get(k);
            final double least = Math.max(LEAST, least(street));
            final double far = Math.max(least, Math.max(needs(street, next(k), true), needs(street, next(k - 2),
                    false)));
            final double corner = turned(street, next(k)) < STRAIGHT ? street.corner() : 0;
            mouths.addAll(mouths(street, far, corner));
        }
        final List<JunctionSection.Lead> leads = leading.isEmpty() ? List.of() : List.of(new
                JunctionSection.Lead(leading.get(0) + " in", leading.get(1) + " out"), new
                        JunctionSection.Lead(leading.get(1) + " in", leading.get(0) + " out"));
        return new JunctionSection(name, mouths, leads, new Given.Derived<>());
    }

    /**
     * How far out a street's mouths are at the least: as far as if it met the others squarely, however it does, for
     * there to be room to turn from any lane into any. Between two ways well apart the edge goes half round an island.
     */
    private double least(final Street street) {
        return street.round() ? street.near() + ISLAND : Math.min(street.corner(), SQUARE) + streets.stream().filter(
                other -> other != street && !other.round()).mapToDouble(other -> Math.max(other.half(true, keeps), other
                        .half(false, keeps))).max().orElse(0);
    }

    /** The mouths of {@code street}, so far from the middle, and {@code corner} the corner after the last of them. */
    List<Mouth> mouths(final Street street, final double far, final double corner) {
        // with the clock the way on the left as one goes out comes first
        final boolean inFirst = keeps == Side.RIGHT;
        final List<Mouth> mouths = new ArrayList<>();
        if ((inFirst ? street.in() : street.out()).isPresent()) {
            final boolean both = street.in().isPresent() && street.out().isPresent();
            mouths.add(mouth(street, inFirst, far, both ? 0 : corner));
        }
        if ((inFirst ? street.out() : street.in()).isPresent()) {
            mouths.add(mouth(street, !inFirst, far, corner));
        }
        return mouths;
    }

    private Street next(final int k) {
        return streets.get(Math.floorMod(k + 1, streets.size()));
    }

    /** How far round with the clock it is from the one street to the other, in degrees. */
    private double turned(final Street one, final Street other) {
        final double turned = (other.bearing() - one.bearing()) % ROUND;
        return turned <= 0 ? turned + ROUND : turned;
    }

    /** How far out a street's mouths are to be for its corner with a neighbour, the one with the clock or the other. */
    private double needs(final Street street, final Street other, final boolean with) {
        final double turned = with ? turned(street, other) : turned(other, street);
        if (turned >= STRAIGHT) {
            return 0;
        }
        final double way = StrictMath.toRadians(turned);
        final double own = street.half(with, keeps);
        final double others = other.half(!with, keeps);
        final double corner = with ? street.corner() : other.corner();
        return (others + own * StrictMath.cos(way)) / StrictMath.sin(way) + corner / StrictMath.tan(way / 2);
    }

    private Mouth mouth(final Street street, final boolean in, final double far, final double corner) {
        final double way = StrictMath.toRadians(street.bearing());
        final boolean right = in != (keeps == Side.RIGHT);
        final Lanes lanes = (in ? street.in() : street.out()).orElseThrow();
        // its left edge as its traffic goes, told across the street to the right as one goes out
        final double near = (right ? 1 : -1) * street.near();
        final double outer = near + (right ? 1 : -1) * lanes.width();
        final double across = in ? Math.max(near, outer) : Math.min(near, outer);
        final Pose at = new Pose(x + far * StrictMath.sin(way) + across * StrictMath.cos(way), z + far * StrictMath.cos(
                way) - across * StrictMath.sin(way), up + (far * street.climbs() - across * street.falls()) / PERCENT,
                street.bearing() + (in ? ROUND / 2 : 0));
        final int sign = in ? -1 : 1;
        return new Mouth(street.name() + (in ? " in" : " out"), street.name() + (street.round() && in ? " in" : ""), in,
                new End(at, new Grade(sign * street.climbs()), new Crossfall(sign * street.falls()), new Curvature(0),
                        lanes), corner);
    }
}
