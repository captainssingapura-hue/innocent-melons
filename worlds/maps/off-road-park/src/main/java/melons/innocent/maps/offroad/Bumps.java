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
 * Small ridges of earth right across the way, one close after another: slowly, each is gone up and down; fast, the
 * wheels are to stay on the ground between them, and springs that are too stiff or too little damped do not let them.
 *
 * @param middle how far across the middle of the way is, in metres
 */
record Bumps(double middle) implements Piece, Laying {

    /** How many there are, how far from one to the next, and how wide they are, in metres. */
    static final int MANY = 20;
    static final double NEXT = 2;
    private static final double WIDE = 12.5;
    private static final double CM = 100;
    /** How high one is, how far each way from its middle it is level on top, and how far it reaches, in centimetres. */
    static final double TALL = 10;
    private static final double LEVEL = 10;
    private static final double REACHES = 50;

    @Override
    public String called() {
        return "Bumps 10 cm";
    }

    @Override
    public double high(final double x, final double z) {
        return 0;
    }

    @Override
    public Plot plot() {
        return new Plot(middle - WIDE / 2, -MANY * NEXT / 2, middle + WIDE / 2, MANY * NEXT / 2);
    }

    @Override
    public Stretch on(final Relief natural) {
        final List<Flat> tops = new ArrayList<>();
        for (int one = 0; one < MANY; one++) {
            final double at = (one + 0.5 - MANY / 2.0) * NEXT * CM;
            tops.add(top(at - REACHES, 0, at - LEVEL, TALL));
            tops.add(top(at - LEVEL, TALL, at + LEVEL, TALL));
            tops.add(top(at + LEVEL, TALL, at + REACHES, 0));
        }
        return new Built(tops, new Materials.Topsoil(), TALL).at(called(), new Spot(middle * CM,
                natural.natural(middle * CM, 0), 0), List.of());
    }

    /** A flat piece all across the way, from so far along and so high to so far along and so high. */
    private Flat top(final double from, final double low, final double to, final double high) {
        final double x = WIDE / 2 * CM;
        return new Flat(List.of(new Spot(-x, low, from), new Spot(x, low, from), new Spot(x, high, to), new Spot(-x,
                high, to)));
    }
}
