package melons.innocent.maps.airfield;

import com.example.fxsuite.texture.materials.Materials;
import java.util.ArrayList;
import java.util.List;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.grounds.works.under.Sheets;

/**
 * Lights of one colour that are seen together. They glow by themselves and light nothing else. What of each stands over
 * the ground breaks off for a wheel, so only its foot, in the ground, is met.
 *
 * @param called what they are called
 * @param lamps  where each is, the middle of its foot, in metres from the runway's middle and over the field
 * @param wide   how wide each is, across the runway, in metres
 * @param deep   and along it
 * @param colour their colour: so much red, green and blue, each of one
 * @param field  how high the field is, in metres
 */
record Lights(String called, List<Spot> lamps, double wide, double deep, Spot colour, double field) implements Laying {

    private static final double CM = 100;
    /** How high they are, in centimetres. */
    static final double TALL = 35;
    /** How far under the ground their feet are, and how deep those go. */
    private static final double UNDER = 5;
    private static final double FOOT = 40;

    Lights {
        lamps = List.copyOf(lamps);
    }

    @Override
    public Stretch on(final Relief natural) {
        final Spot at = lamps.getFirst().plus(new Spot(0, field, 0)).times(CM);
        final List<List<Cast>> feet = new ArrayList<>();
        final List<Patch> seen = new ArrayList<>();
        lamps.forEach(lamp -> {
            final Spot from = lamp.minus(lamps.getFirst()).times(CM);
            feet.add(List.of(cast(from, -UNDER, FOOT)));
            seen.addAll(new Sheets().round(cast(from, TALL, TALL)));
        });
        return new Stretch(called, List.of(), new Stretch.Body(at, new Mass(List.of()).of(feet), new Faces(List.of(),
                List.of(new Sheet(seen, new Cover(new Materials.LitPanel(), colour.across(), colour.up(), colour
                        .along(), false))))), List.of());
    }

    /** One from {@code foot} up to {@code top}, so tall. */
    private Cast cast(final Spot foot, final double top, final double tall) {
        final double half = wide * CM / 2;
        final double length = deep * CM / 2;
        return new Cast(new Flat(List.of(foot.plus(new Spot(-half, top, -length)), foot.plus(new Spot(half, top,
                -length)), foot.plus(new Spot(half, top, length)), foot.plus(new Spot(-half, top, length)))), tall);
    }
}
