package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Arm;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Mouth;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * A mouth of a junction, with the road that ends there: how wide it is, and its lanes. Across it is told from the
 * road's line, to the right going out of the junction above nothing.
 *
 * @param mouth the mouth, by name
 * @param arm   the arm it is of
 * @param road  the road, by name
 * @param starts whether the road starts there, and does not finish there
 * @param out   where the road's line is there, and which way it goes out
 * @param left  how far across its left edge is, below nothing
 * @param right and its right one
 * @param lanes its lanes
 */
public record Opening(String mouth, String arm, String road, boolean starts, Pose out, double left, double right,
                      List<Lane> lanes) implements Scalar {

    /** How wide a lane is, at least, to be one. */
    private static final double LEAST = 100;

    /**
     * A lane there.
     *
     * @param name   what it is called on its road
     * @param in     whether it goes into the junction
     * @param across how far across its middle is
     * @param wide   how wide it is
     */
    public record Lane(String name, boolean in, double across, double wide) implements Scalar {
    }

    public Opening {
        lanes = List.copyOf(lanes);
    }

    /** {@code mouth} of {@code arm} of {@code junction}, where {@code road} ends. */
    Opening(final Junction junction, final Arm arm, final Mouth mouth, final Worked road) {
        this(new Seen(road, junction.gate(mouth).equals(road.road().start())), arm, mouth, junction.pose(mouth));
    }

    private Opening(final Seen seen, final Arm arm, final Mouth mouth, final Pose out) {
        this(mouth.name(), arm.name(), seen.road().road().name(), seen.starts(), out, seen.left(), seen.right(),
                seen.lanes());
    }

    /** A place {@code across} from its line. */
    public Sweep.Spot at(final double across) {
        return new Sweep.Spot(out.x(), out.z()).toward(way().right(), across);
    }

    /** Which way its road goes out. */
    public Sweep.Way way() {
        return new Sweep.Way(out);
    }

    /** A road as it is seen from a junction at one of its ends. */
    private record Seen(Worked road, boolean starts) {

        private double s() {
            return starts ? 0 : road.length();
        }

        double left() {
            return -road.edge(starts ? Side.LEFT : Side.RIGHT, s());
        }

        double right() {
            return road.edge(starts ? Side.RIGHT : Side.LEFT, s());
        }

        List<Lane> lanes() {
            final List<Lane> lanes = new ArrayList<>();
            double across = -road.edge(Side.LEFT, s());
            for (int k = 0; k < road.widths().size(); k++) {
                final double wide = road.widths().get(k).at(s()).wide();
                if (road.road().strips().listed().get(k) instanceof Strip.Lane(final String name, final Strip.Way way)
                        && wide > LEAST) {
                    lanes.add(new Lane(name, starts == (way == Strip.Way.AGAINST), (starts ? 1 : -1) * (across + wide
                            / 2), wide));
                }
                across += wide;
            }
            return lanes;
        }
    }
}
