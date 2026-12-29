package melons.innocent.grounds.stated;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Still;

import java.util.ArrayList;
import java.util.List;

/**
 * A square lake for tests, its middle over nothing, in square pieces of 4 m.
 *
 * @param wide  how many pieces it is each way, an even number
 * @param level how high its top is, in centimetres
 * @param deep  how deep it is all over, in centimetres
 */
record SquareLake(int wide, double level, double deep) {

    static final double PIECE = 400;

    Still.Lying lying() {
        final List<Still.Wet> pieces = new ArrayList<>();
        for (int across = -wide / 2; across < wide / 2; across++) {
            for (int along = -wide / 2; along < wide / 2; along++) {
                final List<Spot> corners = List.of(at(across, along), at(across, along + 1),
                        at(across + 1, along + 1), at(across + 1, along));
                pieces.add(new Still.Wet(corners, List.of(deep, deep, deep, deep)));
            }
        }
        return new Still.Lying(new Spot(0, level, 0), pieces);
    }

    private Spot at(final int across, final int along) {
        return new Spot(across * PIECE, level, along * PIECE);
    }
}
