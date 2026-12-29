package melons.innocent.maps.offroad;

import hue.captains.singapura.tao.ontology.Scalar;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * The pieces that stand on the park's field: north of its middle the climbs, south of it the side slopes, eight of each
 * side by side, from the gentlest in the west to one steeper than tyres hold on in the east.
 *
 * @param all each of them
 */
public record Pieces(List<Piece> all) implements Scalar {

    /** How steep the gentlest is, how much steeper each next one, and how many there are, in degrees. */
    private static final int GENTLEST = 10;
    private static final int STEEPER = 5;
    private static final int MANY = 8;
    /** How far it is from one to the next, and how far across the first begins, in metres: from their sides' foot. */
    private static final double NEXT = 27.5;
    private static final double WEST = -110;

    public Pieces {
        all = List.copyOf(all);
    }

    /** All of them. */
    public Pieces() {
        this(IntStream.range(0, MANY).boxed().<Piece>flatMap(one -> Stream.of(
                new Climb(GENTLEST + STEEPER * one, WEST + NEXT * (one + 0.5)),
                new SideSlope(GENTLEST + STEEPER * one, WEST + NEXT * one))).toList());
    }

    /** How high they are over the field at a spot, in metres: nought where none is. */
    double high(final double across, final double along) {
        if (Math.abs(across) > -WEST) {
            return 0;
        }
        double most = 0;
        for (final Piece piece : all) {
            most = Math.max(most, piece.high(across, along));
        }
        return most;
    }
}
