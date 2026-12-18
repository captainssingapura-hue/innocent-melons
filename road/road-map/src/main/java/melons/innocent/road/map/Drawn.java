package melons.innocent.road.map;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.mapping.Likeness;
import melons.innocent.road.mapping.Mapped;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Stretch;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.List;

/**
 * A road ready to be drawn: its line worked out once, place after place, with how wide it is there, how far off the
 * real line, and what carries it. In metres.
 *
 * @param mapped the road
 * @param places along its line
 * @param middle the furthest east, north, west and south of it: for leaving it out where it is not in sight
 */
record Drawn(Mapped mapped, List<At> places, double[] middle) implements Scalar {

    private static final double METRE = 100;
    private static final double APART = 1_000;

    /** What carries a road at a place. */
    enum Carried {
        GROUND, BRIDGE, TUNNEL
    }

    /**
     * A place along it.
     *
     * @param s       how far along
     * @param x       how far east its right edge is
     * @param z       how far north
     * @param heading which way it heads, in radians
     * @param wide    how wide it is, from its right edge to its left
     * @param off     how far off the real line it is thereabouts
     * @param carried what carries it
     * @param lanes   how far from its right edge each line between two lanes is, and those at the lanes' edges
     */
    record At(double s, double x, double z, double heading, double wide, double off, Carried carried,
              List<Double> lanes) {

        /** How far east the middle of it is. */
        double middleX() {
            return x - Math.cos(heading) * wide / 2;
        }

        /** How far north the middle of it is. */
        double middleZ() {
            return z + Math.sin(heading) * wide / 2;
        }
    }

    /** {@code mapped}, its line laid out as {@code line}. */
    Drawn(final Mapped mapped, final Alignment line) {
        this(mapped, new Working(mapped).places(line));
    }

    private Drawn(final Mapped mapped, final List<At> places) {
        this(mapped, places, new double[] {places.stream().mapToDouble(At::x).min().orElseThrow(),
            places.stream().mapToDouble(At::x).max().orElseThrow(),
            places.stream().mapToDouble(At::z).min().orElseThrow(),
            places.stream().mapToDouble(At::z).max().orElseThrow()});
    }

    /** Whether it is an expressway's carriageway, and not a slip road. */
    boolean main() {
        return mapped.road().asked() instanceof CommonRoad.Expressway;
    }

    /** Whether it is a street, and neither. */
    boolean street() {
        return !main() && !(mapped.road().asked() instanceof CommonRoad.Slip);
    }

    /** A road's places worked out. */
    private record Working(Mapped mapped) {

        List<At> places(final Alignment line) {
            final double length = line.road().length();
            final int steps = (int) Math.max(1, Math.ceil(length / APART));
            final List<Double> misses = new Likeness().misses(mapped, line);
            final double[] stations = mapped.real().stations();
            final double scale = length / stations[stations.length - 1];
            final List<At> places = new ArrayList<>();
            int near = 0;
            for (int k = 0; k <= steps; k++) {
                final double s = length * k / steps;
                while (near < stations.length - 1 && stations[near + 1] * scale < s) {
                    near++;
                }
                final double off = Math.max(misses.get(near), misses.get(Math.min(near + 1, misses.size() - 1)));
                final Pose at = line.at(s);
                final double heading = Math.toRadians(at.heading());
                final double right = line.road().edge(Side.RIGHT, s);
                places.add(new At(s / METRE, (at.x() + Math.cos(heading) * right) / METRE, (at.z() - Math.sin(heading)
                        * right) / METRE, heading, (line.road().edge(Side.LEFT, s) + right) / METRE, off / METRE,
                        carried(s), lanes(line, s)));
            }
            return places;
        }

        private List<Double> lanes(final Alignment line, final double s) {
            final List<Double> lanes = new ArrayList<>();
            double across = 0;
            for (int k = line.road().widths().size() - 1; k >= 0; k--) {
                final double wide = line.road().widths().get(k).at(s).wide() / METRE;
                if (line.road().road().strips().listed().get(k) instanceof Strip.Lane && wide > 0.5) {
                    if (lanes.isEmpty()) {
                        lanes.add(across);
                    }
                    lanes.add(across + wide);
                }
                across += wide;
            }
            return lanes;
        }

        private Carried carried(final double s) {
            return mapped.road().carried().stream().filter(stretch -> stretch.from() <= s && s <= stretch.to())
                    .findFirst().map(Stretch::carrier).map(carrier -> carrier instanceof Carrier.Tunnel ? Carried.TUNNEL
                            : Carried.BRIDGE).orElse(Carried.GROUND);
        }
    }
}
