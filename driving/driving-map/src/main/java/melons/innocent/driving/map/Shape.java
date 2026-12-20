package melons.innocent.driving.map;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * A piece of a road as it is seen from above, ready to be drawn. In centimetres.
 *
 * @param of      the road it is of, or the intersection
 * @param section and the section
 * @param road    whether it is a road's own
 * @param up      how high it is, about: what is higher is drawn over it
 * @param round   its edge all the way round
 * @param edges   those of its edges that nothing is driven over
 * @param lanes   the lines between its lanes that go one way
 * @param middles those between what goes the one way and what goes the other
 * @param along   the line it is drawn as from afar; nothing, of a junction
 * @param box     the furthest west, east, south and north of it
 */
record Shape(String of, String section, boolean road, double up, List<At> round, List<List<At>> edges,
             List<List<At>> lanes, List<List<At>> middles, List<At> along, Box box) implements Scalar {

    /** A place on the map: how far east, and how far north. */
    record At(double x, double z) implements Scalar {
    }

    /** A box over the map. */
    record Box(double west, double east, double south, double north) implements Scalar {

        /** Whether any of it is within {@code reach} of a place. */
        boolean near(final double x, final double z, final double reach) {
            return x > west - reach && x < east + reach && z > south - reach && z < north + reach;
        }
    }

    Shape {
        round = List.copyOf(round);
        edges = List.copyOf(edges);
        lanes = List.copyOf(lanes);
        middles = List.copyOf(middles);
        along = List.copyOf(along);
    }

    Shape(final String of, final String section, final boolean road, final double up, final List<At> round,
          final List<List<At>> edges, final List<List<At>> lanes, final List<List<At>> middles, final List<At> along) {
        this(of, section, road, up, round, edges, lanes, middles, along, new Box(round.stream().mapToDouble(At::x).min()
                .orElseThrow(), round.stream().mapToDouble(At::x).max().orElseThrow(), round.stream().mapToDouble(At::z)
                        .min().orElseThrow(), round.stream().mapToDouble(At::z).max().orElseThrow()));
    }
}
