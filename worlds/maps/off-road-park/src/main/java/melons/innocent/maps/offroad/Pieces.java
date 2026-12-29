package melons.innocent.maps.offroad;

import hue.captains.singapura.tao.ontology.Scalar;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import melons.innocent.grounds.core.Ground;

/**
 * The pieces that stand on the park's field: north of its middle the climbs, south of it the side slopes, eight of each
 * side by side, from the gentlest in the west to one steeper than tyres hold on in the east. East of them the strips, a
 * kind of ground to each, beginning with what holds best.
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
    /** How far across the first strip begins, in metres: on a line all the land's points lie on, as the others do. */
    private static final double STRIPS = 120;

    public Pieces {
        all = List.copyOf(all);
    }

    /** All of them. */
    public Pieces() {
        this(Stream.concat(IntStream.range(0, MANY).boxed().<Piece>flatMap(one -> Stream.of(
                new Climb(GENTLEST + STEEPER * one, WEST + NEXT * (one + 0.5)),
                new SideSlope(GENTLEST + STEEPER * one, WEST + NEXT * one))), Stream.of(
                new Strip("Tarmac", Ground.ASPHALT, STRIPS),
                new Strip("Gravel", Ground.SCREE, STRIPS + Strip.WIDE),
                new Strip("Dirt", Ground.SOIL, STRIPS + 2 * Strip.WIDE),
                new Strip("Grass", Ground.GRASS, STRIPS + 3 * Strip.WIDE),
                new Strip("Sand", Ground.SAND, STRIPS + 4 * Strip.WIDE),
                new Strip("Mud", Ground.MUD, STRIPS + 5 * Strip.WIDE),
                new Strip("Snow", Ground.SNOW, STRIPS + 6 * Strip.WIDE))).toList());
    }

    /** What the field is made of at a spot: what the piece there is, and grass where none is. */
    Ground ground(final double across, final double along) {
        for (final Piece piece : all) {
            if (piece.ground() != Ground.GRASS && piece.plot().has(across, along)) {
                return piece.ground();
            }
        }
        return Ground.GRASS;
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
