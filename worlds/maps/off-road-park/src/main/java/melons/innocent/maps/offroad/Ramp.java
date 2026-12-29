package melons.innocent.maps.offroad;

import com.example.fxsuite.taxonomy.Node;
import java.util.ArrayList;
import java.util.List;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;

/**
 * A way up from the west that ends sheer: with a level deck on top to go slowly off the end of; or with none, so that
 * whoever comes to it fast is thrown up off it.
 *
 * @param called  what it is called
 * @param degrees how steep it goes up
 * @param tall    how high it ends, in metres
 * @param deck    how long its top is level, in metres; nothing, where it ends as it goes up
 * @param of      what it is made of
 * @param west    how far across it begins, in metres
 * @param middle  how far along the middle of its way is
 */
record Ramp(String called, double degrees, double tall, double deck, Node of, double west, double middle) implements
        Piece, Laying {

    /** How wide it is, in metres. */
    private static final double WIDE = 6;
    private static final double CM = 100;

    /** How far it goes to come to its full height, in metres. */
    double rises() {
        return tall / Math.tan(Math.toRadians(degrees));
    }

    @Override
    public double high(final double x, final double z) {
        return 0;
    }

    @Override
    public Plot plot() {
        return new Plot(west, middle - WIDE / 2, west + rises() + deck, middle + WIDE / 2);
    }

    @Override
    public Stretch on(final Relief natural) {
        final List<Flat> tops = new ArrayList<>(List.of(top(0, 0, rises(), tall)));
        if (deck > 0) {
            tops.add(top(rises(), tall, rises() + deck, tall));
        }
        return new Built(tops, of, tall * CM).at(called, new Spot(west * CM, natural.natural(west * CM, middle * CM),
                middle * CM), List.of());
    }

    /** A flat piece all across its way, from so far on and so high to so far on and so high, in metres. */
    private Flat top(final double from, final double low, final double to, final double high) {
        final double z = WIDE / 2 * CM;
        return new Flat(List.of(new Spot(from * CM, low * CM, -z), new Spot(to * CM, high * CM, -z), new Spot(to * CM,
                high * CM, z), new Spot(from * CM, low * CM, z)));
    }
}
