package melons.innocent.maps.offroad;

import com.example.fxsuite.texture.materials.Materials;
import java.util.List;
import java.util.stream.IntStream;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;

/**
 * Round posts of timber in a row, as far from one to the next each time: along the way, to be gone in and out between;
 * or across it, to be gone through.
 *
 * @param called what they are called
 * @param many   how many there are
 * @param next   how far it is from the middle of one to the middle of the next, in metres
 * @param along  whether the row lies along the way, from west to east, and not across it
 * @param across how far across the middle of the row is, in metres
 * @param middle and how far along
 */
record Posts(String called, int many, double next, boolean along, double across, double middle) implements Piece,
        Laying {

    /** How high a post is, how thick, and how far beyond them they are marked, in metres; and how many sides it has. */
    private static final double TALL = 1.2;
    static final double THICK = 0.2;
    private static final double MARKED = 1;
    private static final int SIDES = 8;
    private static final double CM = 100;

    /** How far from the middle of the row the middle of one is. */
    double from(final int one) {
        return (one - (many - 1) / 2.0) * next;
    }

    @Override
    public double high(final double x, final double z) {
        return 0;
    }

    @Override
    public Plot plot() {
        final double row = (many - 1) * next / 2 + MARKED;
        final double beside = 2 * MARKED;
        return new Plot(across - (along ? row : beside), middle - (along ? beside : row), across + (along ? row
                : beside), middle + (along ? beside : row));
    }

    @Override
    public Stretch on(final Relief natural) {
        return new Built(IntStream.range(0, many).mapToObj(one -> top(from(one) * CM)).toList(),
                new Materials.Timber(), TALL * CM).at(called, new Spot(across * CM, natural.natural(across * CM, middle
                        * CM), middle * CM), List.of());
    }

    /** The top of the one whose middle is so far from the middle of the row, in centimetres. */
    private Flat top(final double from) {
        final double round = THICK / 2 * CM;
        return new Flat(IntStream.range(0, SIDES).mapToObj(side -> {
            final double way = 2 * Math.PI * (side + 0.5) / SIDES;
            return new Spot((along ? from : 0) - round * Math.sin(way), TALL * CM, (along ? 0 : from) + round
                    * Math.cos(way));
        }).toList());
    }
}
