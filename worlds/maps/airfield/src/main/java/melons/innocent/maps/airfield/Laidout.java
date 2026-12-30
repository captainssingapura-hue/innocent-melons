package melons.innocent.maps.airfield;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;

import java.util.List;
import java.util.stream.Stream;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.onboard.Airstrip;

/**
 * What is laid on the airfield, and what a system on board is told of it: a paved runway from south to north through
 * the
 * field's middle; a strip of grass beside it in the west; a taxiway along it in the east, joined to it twice, with a
 * stand; and in the hills in the east a strip of gravel, that goes up from west to east, is landed on that way and left
 * the other.
 */
record Laidout() {

    // in metres
    static final double RUNWAY = 1_800;
    static final double PAVED = 45;
    static final double GRASS = 700;
    static final double MOWN = 30;
    private static final double GRASS_AT = -150;
    static final double HILL = 450;
    static final double CLEARED = 24;
    static final double STEEP = 0.09;
    private static final double TAXIWAY = 15;
    private static final double TAXIWAY_AT = 100;
    /** How steeply each is come down to, in degrees. */
    private static final double RUNWAY_GLIDES = 3.5;
    private static final double GRASS_GLIDES = 4.5;
    private static final double HILL_GLIDES = 5;

    /** The middle of the hill strip's foot, over the field. */
    Spot hill() {
        return new Spot(2_800, 62, 800);
    }

    private Slab paved(final String called, final double across, final double along, final double far, final double
                       wide, final List<Mark> marks) {
        return new Slab(called, new Spot(across, 0, along), 0, far, wide, 0, new Materials.Asphalt(), marks, true);
    }

    Slab runway() {
        return new Slab("the runway", new Spot(0, 0, -RUNWAY / 2), 0, RUNWAY, PAVED, 0, new Materials.Asphalt(), new
                Paint( RUNWAY, PAVED, 36).marks(), false);
    }

    Slab grass() {
        return strip("the grass strip", new Spot(GRASS_AT, 0, -GRASS / 2), 0, GRASS, MOWN, 0, new Materials
                .FadedTurf());
    }

    Slab hills() {
        return strip("the hill strip", hill(), Math.PI / 2, HILL, CLEARED, STEEP, new Materials.Gravel());
    }

    /** One with nothing painted on it but short white bars across each corner. */
    private Slab strip(final String called, final Spot from, final double heading, final double far, final double wide,
                       final double steep, final Node of) {
        final double half = wide / 2;
        return new Slab(called, from, heading, far, wide, steep, of, Stream.of(1.0, far - 2).flatMap(on -> Stream.of(new
                Mark(-half + 1, -half + 7, on, on + 1), new Mark(half - 7, half - 1, on, on + 1))).toList(), false);
    }

    /** The taxiway, what joins it to the runway, and the stand. */
    List<Slab> beside() {
        final double half = TAXIWAY / 2;
        final double edge = PAVED / 2;
        final double joins = TAXIWAY_AT - half - edge;
        final Mark line = new Mark(-0.15, 0.15, 0, 600);
        final Mark across = new Mark(-joins / 2, joins / 2, half - 0.15, half + 0.15);
        return List.of(paved("the taxiway", TAXIWAY_AT, -890, 600, TAXIWAY, List.of(line)),
                paved("the taxiway's south end", edge + joins / 2, -890, TAXIWAY, joins, List.of(across)),
                paved("the taxiway's north end", edge + joins / 2, -305, TAXIWAY, joins, List.of(across)),
                paved("the stand", TAXIWAY_AT + half + 60, -420, 130, 120, List.of()));
    }

    /** All of it. */
    List<Slab> all() {
        return Stream.concat(Stream.of(runway(), grass(), hills()), beside().stream()).toList();
    }

    /** What there is to land on, on a field so high. */
    List<Airstrip> strips(final double field) {
        final Airstrip.Use runway = use(RUNWAY_GLIDES, true, true);
        final Airstrip.Use grass = use(GRASS_GLIDES, true, true);
        return List.of(strip("Main", runway(), field, runway, runway), strip("Grass", grass(), field, grass, grass),
                strip("Hill", hills(), field, use(HILL_GLIDES, true, false), use(HILL_GLIDES, false, true)));
    }

    private Airstrip.Use use(final double degrees, final boolean landed, final boolean left) {
        return new Airstrip.Use(Math.toRadians(degrees), landed, left);
    }

    private Airstrip strip(final String called, final Slab slab, final double field, final Airstrip.Use on,
                           final Airstrip.Use back) {
        final Spot up = new Spot(0, field + Laid.OVER / 100, 0);
        return new Airstrip(called, slab.at(0, 0).plus(up), slab.at(0, slab.far()).plus(up), slab.wide(), on, back);
    }
}
