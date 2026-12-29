package melons.innocent.maps.offroad;

import com.example.fxsuite.texture.materials.Materials;
import java.util.List;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;

/**
 * A slab of concrete right across the way, square at every edge: a step up on to it, room for a whole car on top, and
 * the same step down.
 *
 * @param centimetres how high it is, in centimetres
 * @param middle      how far across its middle is, in metres
 * @param along       and how far along
 */
record Kerb(int centimetres, double middle, double along) implements Piece, Laying {

    /** How wide it is, and how far each way along from its middle it goes, in metres. */
    private static final double WIDE = 12.5;
    private static final double HALF = 5;
    private static final double CM = 100;

    @Override
    public String called() {
        return "Kerb " + centimetres + " cm";
    }

    @Override
    public double high(final double x, final double z) {
        return 0;
    }

    @Override
    public Plot plot() {
        return new Plot(middle - WIDE / 2, along - HALF, middle + WIDE / 2, along + HALF);
    }

    @Override
    public Stretch on(final Relief natural) {
        final double x = WIDE / 2 * CM;
        final double z = HALF * CM;
        final Flat top = new Flat(List.of(new Spot(-x, centimetres, -z), new Spot(x, centimetres, -z), new Spot(x,
                centimetres, z), new Spot(-x, centimetres, z)));
        return new Built(List.of(top), new Materials.Concrete(), centimetres).at(called(), new Spot(middle * CM,
                natural.natural(middle * CM, along * CM), along * CM), List.of());
    }
}
