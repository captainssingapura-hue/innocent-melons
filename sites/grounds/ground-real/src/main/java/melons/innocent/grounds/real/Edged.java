package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.Cover;
import melons.innocent.grounds.leaves.CoverGrid;
import java.util.function.IntBinaryOperator;

/**
 * What covers a spot, as the land-cover map has it, but with edges as they are on the ground and not as the map's
 * squares are. The map has one kind for each square of some 10 m. A spot here is of the kind that weighs most among
 * the four squares whose middles are round it, each by how near it is, which rounds the corners; and it is looked for
 * a few metres to one side, by chance that lies in patches, so an edge wanders as a wood's does. In the midst of a
 * wood or a meadow it is as the map has it.
 *
 * @param place the place
 * @param seen  the map
 */
record Edged(Place place, CoverGrid seen) {

    /** How many squares the map has to a degree, each way. */
    private static final double SQUARES = 12_000;
    /** How far an edge wanders to either side at most, in metres, broadly and in its small breaks. */
    private static final double BROADLY = 5;
    private static final double SMALLY = 2;
    /** How long its wanderings are, in centimetres. */
    private static final double BROAD = 1_600;
    private static final double SMALL = 450;
    private static final Mottled EAST = new Mottled(BROAD, 11);
    private static final Mottled NORTH = new Mottled(BROAD, 12);
    private static final Mottled EAST_TOO = new Mottled(SMALL, 13);
    private static final Mottled NORTH_TOO = new Mottled(SMALL, 14);

    /** What covers the spot so far across and along from the place's middle, in centimetres. */
    Cover at(final double across, final double along) {
        final double east = across / 100 + wandered(EAST, EAST_TOO, across, along);
        final double north = along / 100 + wandered(NORTH, NORTH_TOO, across, along);
        return weighed(place.east(east) * SQUARES - 0.5, place.north(north) * SQUARES - 0.5);
    }

    private double wandered(final Mottled broad, final Mottled small, final double across, final double along) {
        return BROADLY * (2 * broad.at(across, along) - 1) + SMALLY * (2 * small.at(across, along) - 1);
    }

    /** The kind that weighs most, so many squares and parts of one east and north, counted from their middles. */
    private Cover weighed(final double east, final double north) {
        final double west = Math.floor(east);
        final double south = Math.floor(north);
        final double x = east - west;
        final double z = north - south;
        final Cover[] round = {square(west, south), square(west + 1, south), square(west, south + 1), square(west + 1,
                south + 1)};
        if (round[0] == round[1] && round[0] == round[2] && round[0] == round[3]) {
            return round[0];
        }
        final double[] weighs = {(1 - x) * (1 - z), x * (1 - z), (1 - x) * z, x * z};
        final IntBinaryOperator heavier = (one, other) -> all(round, weighs, other) > all(round, weighs, one) ? other
                : one;
        return round[heavier.applyAsInt(heavier.applyAsInt(0, 1), heavier.applyAsInt(2, 3))];
    }

    /** How much the squares of the same kind as one of them weigh together. */
    private double all(final Cover[] round, final double[] weighs, final int one) {
        double sum = 0;
        for (int at = 0; at < round.length; at++) {
            sum += round[at] == round[one] ? weighs[at] : 0;
        }
        return sum;
    }

    /** What the map has at the middle of a square. */
    private Cover square(final double east, final double north) {
        return seen.at((north + 0.5) / SQUARES, (east + 0.5) / SQUARES);
    }
}
