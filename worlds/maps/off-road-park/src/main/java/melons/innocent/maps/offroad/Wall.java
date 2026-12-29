package melons.innocent.maps.offroad;

import com.example.fxsuite.texture.materials.Materials;
import java.util.ArrayList;
import java.util.List;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;

/**
 * A wall of concrete to run into, come to from the west: square across the way, or turned from that, so that whoever
 * runs into it is turned aside along it.
 *
 * @param called      what it is called
 * @param centimetres how high it is, in centimetres
 * @param degrees     how far it is turned from square across the way
 * @param across      how far across its middle is, in metres
 * @param middle      and how far along
 */
record Wall(String called, int centimetres, int degrees, double across, double middle) implements Piece, Laying {

    /** How long it is, how thick, and how far beyond it is marked, in metres. */
    private static final double LONG = 8;
    static final double THICK = 0.3;
    private static final double MARKED = 1;
    private static final double CM = 100;

    @Override
    public double high(final double x, final double z) {
        return 0;
    }

    @Override
    public Plot plot() {
        final double way = Math.toRadians(degrees);
        final double x = LONG / 2 * Math.sin(way) + THICK / 2 * Math.cos(way) + MARKED;
        final double z = LONG / 2 * Math.cos(way) + THICK / 2 * Math.sin(way) + MARKED;
        return new Plot(across - x, middle - z, across + x, middle + z);
    }

    @Override
    public Stretch on(final Relief natural) {
        final double way = Math.toRadians(degrees);
        final double half = LONG / 2 * CM;
        final double thick = THICK / 2 * CM;
        final List<Spot> corners = new ArrayList<>();
        for (final double[] corner : new double[][] {{-thick, -half}, {thick, -half}, {thick, half}, {-thick, half}}) {
            corners.add(new Spot(corner[0] * Math.cos(way) + corner[1] * Math.sin(way), centimetres, corner[1]
                    * Math.cos(way) - corner[0] * Math.sin(way)));
        }
        return new Built(List.of(new Flat(corners)), new Materials.Concrete(), centimetres).at(called, new Spot(across
                * CM, natural.natural(across * CM, middle * CM), middle * CM), List.of());
    }
}
