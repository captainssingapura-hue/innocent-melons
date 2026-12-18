package melons.innocent.road.survey;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Arm;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Mouth;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Streets gathered to a place, to be made a junction: their mouths put as near its middle as their corners have room,
 * and no nearer than {@code least}. However many they are.
 *
 * @param name    what the junction is called
 * @param x       where its middle is across the map, in centimetres
 * @param z       and along it
 * @param up      how high it is
 * @param streets them, in any order
 * @param least   how near the middle a mouth may be
 */
public record Gathering(String name, double x, double z, double up, List<Street> streets, double least)
        implements Scalar {

    /** Two streets that go on from each other as good as straight have no corner between them, in degrees. */
    private static final double STRAIGHT = 176;

    /**
     * A street that comes there.
     *
     * @param name    what its arm is called
     * @param bearing which way it goes out, in degrees round from along the map toward across it
     * @param roads   its roads, left to right going out
     * @param corner  how far round a corner off it is to be, in centimetres
     */
    public record Street(String name, double bearing, List<Way> roads, double corner) implements Scalar {

        public Street {
            roads = List.copyOf(roads);
        }

        /** Its bearing, from nothing up to once round. */
        private double round() {
            return (bearing % 360 + 360) % 360;
        }

        private double left() {
            return -roads.stream().mapToDouble(road -> road.across() + road.left()).min().orElseThrow();
        }

        private double right() {
            return roads.stream().mapToDouble(road -> road.across() + road.right()).max().orElseThrow();
        }
    }

    /**
     * A road of a street.
     *
     * @param mouth  what its mouth is called
     * @param across how far across from the way out of the middle its line is, to the right above nothing
     * @param left   how far across from its line its left edge is, going out
     * @param right  and its right one
     */
    public record Way(String mouth, double across, double left, double right) implements Scalar {
    }

    public Gathering {
        streets = streets.stream().sorted(Comparator.comparingDouble(Street::round)).toList();
    }

    /** The junction they make. */
    public Junction junction() {
        final List<Arm> arms = new ArrayList<>();
        for (int k = 0; k < streets.size(); k++) {
            final Street street = streets.get(k);
            final Street next = streets.get((k + 1) % streets.size());
            final double far = far(k);
            arms.add(new Arm(street.name(), street.roads().stream().map(road -> mouth(street, road, far)).toList(),
                    new Given.Stated<>(Math.min(street.corner(), next.corner()))));
        }
        return new Junction(name, x, z, up, arms);
    }

    /** How far out the mouths of the {@code k}th street are: as far as its corners on either side ask. */
    private double far(final int k) {
        final Street street = streets.get(k);
        final Street next = streets.get((k + 1) % streets.size());
        final Street before = streets.get((k + streets.size() - 1) % streets.size());
        return Math.max(least, Math.max(far(between(street, next), street.right(), next.left(), Math.min(
                street.corner(), next.corner())), far(between(before, street), street.left(), before.right(),
                        Math.min(street.corner(), before.corner()))));
    }

    /**
     * How far out a street's mouth is, its edge {@code own} across, for a corner {@code corner} round to another's
     * edge, {@code other} across from that, {@code turned} from it.
     */
    private double far(final double turned, final double own, final double other, final double corner) {
        if (turned > STRAIGHT) {
            return 0;
        }
        final double angle = Math.toRadians(turned);
        return (other + own * StrictMath.cos(angle)) / StrictMath.sin(angle) + corner / StrictMath.tan(angle / 2);
    }

    private double between(final Street one, final Street other) {
        final double turned = (other.round() - one.round() + 360) % 360;
        return turned == 0 ? 360 : turned;
    }

    private Mouth mouth(final Street street, final Way road, final double far) {
        final double way = Math.toRadians(street.bearing());
        final double across = StrictMath.sin(way);
        final double along = StrictMath.cos(way);
        return new Mouth(road.mouth(), far * across + road.across() * along, far * along - road.across() * across,
                street.bearing());
    }
}
