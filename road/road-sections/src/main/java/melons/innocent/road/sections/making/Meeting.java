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
     * @param in      what lies across its way in; and out
     * @param out     its way out
     * @param median  how far apart the two are, in centimetres
     * @param climbs  how it rises going out, in percent
     * @param falls   how it falls across, to the right as one goes out, in percent
     * @param corner  how far round the corner is to the next street with the clock, in centimetres
     */
    public record Street(String name, double bearing, Lanes in, Lanes out, double median, double climbs, double falls,
                         double corner) implements Scalar {

        double half(final boolean right, final Side keeps) {
            return median / 2 + (right == (keeps == Side.RIGHT) ? out : in).width();
        }
    }

    private static final double PERCENT = 100;
    private static final double ROUND = 360;
    /** Streets that go on from each other within so many degrees have no corner between them. */
    private static final double STRAIGHT = 176;
    /** How far from the middle a mouth is, at the least, in centimetres. */
    private static final double LEAST = 1_200;

    public Meeting {
        streets = streets.stream().sorted(Comparator.comparingDouble((Street street) -> Math.floorMod((long) (street
                .bearing() * 1e6), (long) (ROUND * 1e6)))).toList();
    }

    /** The junction, the two ways of each street that {@code leading} names as from and to leading through it. */
    public JunctionSection laid(final List<String> leading) {
        final List<Mouth> mouths = new ArrayList<>();
        for (int k = 0; k < streets.size(); k++) {
            final Street street = streets.get(k);
            final double far = Math.max(LEAST, Math.max(needs(street, next(k), true), needs(street, next(k - 2),
                    false)));
            final double corner = turned(street, next(k)) < STRAIGHT ? street.corner() : 0;
            // with the clock the way on the left as one goes out comes first
            final boolean inFirst = keeps == Side.RIGHT;
            mouths.add(mouth(street, inFirst, far, 0));
            mouths.add(mouth(street, !inFirst, far, corner));
        }
        final List<JunctionSection.Lead> leads = leading.isEmpty() ? List.of() : List.of(new
                JunctionSection.Lead(leading.get(0) + " in", leading.get(1) + " out"), new
                        JunctionSection.Lead(leading.get(1) + " in", leading.get(0) + " out"));
        return new JunctionSection(name, mouths, leads, new Given.Derived<>());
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
        final Lanes lanes = in ? street.in() : street.out();
        // its left edge as its traffic goes, told across the street to the right as one goes out
        final double near = (right ? 1 : -1) * street.median() / 2;
        final double outer = near + (right ? 1 : -1) * lanes.width();
        final double across = in ? Math.max(near, outer) : Math.min(near, outer);
        final Pose at = new Pose(x + far * StrictMath.sin(way) + across * StrictMath.cos(way), z + far * StrictMath.cos(
                way) - across * StrictMath.sin(way), up + (far * street.climbs() - across * street.falls()) / PERCENT,
                street.bearing() + (in ? ROUND / 2 : 0));
        final int sign = in ? -1 : 1;
        return new Mouth(street.name() + (in ? " in" : " out"), street.name(), in, new End(at, new Grade(sign * street
                .climbs()), new Crossfall(sign * street.falls()), new Curvature(0), lanes), corner);
    }
}
