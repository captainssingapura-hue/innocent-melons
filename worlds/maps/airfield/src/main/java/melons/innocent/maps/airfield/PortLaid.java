package melons.innocent.maps.airfield;

import com.example.fxsuite.texture.materials.Materials;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.onboard.Airstrip;

/**
 * What is laid at the airport: a runway from south to north through its middle, long and wide enough for the heaviest
 * airliner there is; a taxiway along all of it in the east, joined to it four times; and beside that an apron, with
 * stands for the widest.
 */
record PortLaid() {

    // in metres
    static final double RUNWAY = 3_800;
    static final double WIDE = 60;
    private static final double TAXIWAY = 25;
    private static final double TAXIWAY_AT = 200;
    /** How wide each of what joins the two is, and how many there are. */
    private static final double JOIN = 40;
    private static final int JOINS = 4;
    /** How deep the apron is, how far apart its stands are, how many, and where the first begins. */
    private static final double APRON = 160;
    private static final double APART = 92;
    private static final int STANDS = 6;
    private static final double BEGINS = -900;
    /** How far from the apron's far edge an aeroplane's nose stands. */
    private static final double NOSE = 25;
    private static final double LINE = 0.15;
    /** How steeply it is come down to, in degrees. */
    private static final double GLIDES = 3;

    Slab runway() {
        return new Slab("the runway", new Spot(0, 0, -RUNWAY / 2), 0, RUNWAY, WIDE, 0, new Materials.Asphalt(), new
                Paint(RUNWAY, WIDE, 36).marks(), false);
    }

    /** All of it, the runway first. */
    List<Slab> all() {
        final List<Slab> all = new ArrayList<>(List.of(runway(), paved("the taxiway", TAXIWAY_AT, -RUNWAY / 2, RUNWAY,
                TAXIWAY, List.of(new Mark(-LINE, LINE, 0, RUNWAY))), apron()));
        final double joins = TAXIWAY_AT - TAXIWAY / 2 - WIDE / 2;
        for (int k = 0; k < JOINS; k++) {
            all.add(paved("taxiway " + (char) ('A' + k), WIDE / 2 + joins / 2, -RUNWAY / 2 + (RUNWAY - JOIN) * k
                    / (JOINS - 1), JOIN, joins, List.of(new Mark(-joins / 2, joins / 2, JOIN / 2 - LINE, JOIN / 2
                            + LINE))));
        }
        return all;
    }

    /** Along the taxiway, a line into each stand and a bar where the nose wheel stops. */
    private Slab apron() {
        final double half = APRON / 2;
        final List<Mark> marks = Stream.iterate(0, k -> k < STANDS, k -> k + 1).map(k -> (k + 0.5) * APART).flatMap(
                on -> Stream.of(new Mark(-half, half - NOSE, on - LINE, on + LINE), new Mark(half - NOSE, half - NOSE
                        + 2 * LINE, on - 3, on + 3))).toList();
        return paved("the apron", TAXIWAY_AT + TAXIWAY / 2 + half, BEGINS, STANDS * APART, APRON, marks);
    }

    private Slab paved(final String called, final double across, final double along, final double far,
                       final double wide, final List<Mark> marks) {
        return new Slab(called, new Spot(across, 0, along), 0, far, wide, 0, new Materials.Asphalt(), marks, true);
    }

    /** What there is to land on, on land so high. */
    List<Airstrip> strips(final double field) {
        final Airstrip.Use both = new Airstrip.Use(Math.toRadians(GLIDES), true, true);
        final Spot up = new Spot(0, field + Laid.OVER / 100, 0);
        return List.of(new Airstrip("Main", runway().at(0, 0).plus(up), runway().at(0, RUNWAY).plus(up), WIDE, both,
                both));
    }
}
