package melons.innocent.core.free;

import java.util.List;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Lump;

/**
 * How a thing's weight is spread through it: what is heavy in it for its size where that is, and the rest through the
 * box round it, so placed that the middle of all is where it is said to be.
 *
 * @param mass  how heavy all of it is
 * @param lumps what is heavy in it, each where it is
 * @param along how much of what a box is hard to turn by about its length it is
 */
public record Spread(double mass, List<Lump> lumps, double along) {

    public Spread {
        lumps = List.copyOf(lumps);
    }

    /** How hard it is to turn about {@code middle}, the box round it {@code size}: about each way through that. */
    public Spot turning(final Spot size, final Spot middle) {
        double rest = mass;
        Spot pulls = new Spot(0, 0, 0);
        Spot all = new Spot(0, 0, 0);
        for (final Lump lump : lumps) {
            final Spot from = lump.at().minus(middle);
            rest -= lump.mass();
            pulls = pulls.plus(from.times(lump.mass()));
            all = all.plus(about(from).times(lump.mass()));
        }
        final double twelfth = rest / 12;
        final Spot spread = about(size).times(twelfth);
        return all.plus(new Spot(spread.across(), spread.up(), along * spread.along())).plus(about(pulls.times(1
                / rest)).times(rest));
    }

    /** How far {@code from} is from each of the lines through nothing, squared. */
    private Spot about(final Spot from) {
        final double across = from.across() * from.across();
        final double up = from.up() * from.up();
        final double along = from.along() * from.along();
        return new Spot(up + along, across + along, across + up);
    }
}
