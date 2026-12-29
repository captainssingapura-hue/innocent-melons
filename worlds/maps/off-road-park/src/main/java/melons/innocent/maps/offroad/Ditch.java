package melons.innocent.maps.offroad;

import com.example.fxsuite.texture.materials.Materials;
import java.util.List;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Pad;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;

/**
 * A ditch dug right across the way, its sides steep and of bare earth, gravel in its bottom.
 *
 * @param decimetres how wide it is at the top, in tenths of a metre
 * @param deep       how deep it is down to the gravel, in centimetres
 * @param middle     how far across its middle is, in metres
 * @param along      and how far along
 */
record Ditch(int decimetres, double deep, double middle, double along) implements Piece, Laying {

    /** How wide the way it is dug across is, and how far beyond the ditch it is marked, in metres. */
    private static final double WIDE = 12.5;
    private static final double MARKED = 1;
    private static final double CM = 100;
    /** How much its sides go up for as much out, and how deep the gravel in it is, in centimetres. */
    private static final double RISE = 1.5;
    private static final double GRAVEL = 6;
    /** How far beyond its edge what digs it goes, so that its sides are out of the land by then. */
    private static final double OUT = 5;

    @Override
    public String called() {
        return "Ditch " + decimetres / 10 + "." + decimetres % 10 + " m";
    }

    @Override
    public double high(final double x, final double z) {
        return 0;
    }

    @Override
    public Plot plot() {
        final double half = decimetres / 20.0 + MARKED;
        return new Plot(middle - WIDE / 2, along - half, middle + WIDE / 2, along + half);
    }

    @Override
    public Stretch on(final Relief natural) {
        final double land = natural.natural(middle * CM, along * CM);
        // how far each way it is at the top of the gravel, and at the bottom of that
        final double wide = WIDE / 2 * CM - deep / RISE;
        final double half = decimetres * 5 - deep / RISE;
        final double under = GRAVEL / RISE;
        final Pad pit = new Pad(middle * CM, along * CM, wide - under, half - under, land - deep - GRAVEL, RISE, (deep
                + GRAVEL) / RISE + OUT);
        final Flat gravel = new Flat(List.of(new Spot(-wide, 0, -half), new Spot(wide, 0, -half), new Spot(wide, 0,
                half), new Spot(-wide, 0, half)));
        return new Built(List.of(gravel), new Materials.Gravel(), 0).at(called(), new Spot(middle * CM,
                land - deep, along * CM), List.of(pit));
    }
}
