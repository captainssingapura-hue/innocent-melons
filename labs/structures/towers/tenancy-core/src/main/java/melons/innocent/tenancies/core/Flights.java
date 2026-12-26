package melons.innocent.tenancies.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A tenancy's own straight stair, a flight from each of its floors to the next: each flight as many risers as keep
 * each no higher than the most a riser may be, its treads solid down to the floor it stands on, rising toward the most
 * along; the next flight beside it further across, so none stands over the hole left for another. Over each flight
 * the floor above is left open where whoever climbs would else strike their head on it, with a rail round the hole.
 */
public record Flights(Stair.Straight stair, Levels levels) {

    /** How high a riser may be at the most, and how much clear room a climber is left over a tread. */
    static final double RISER = 17.5;
    private static final double CLEAR = 210;
    /** How many treads more are left open below the first that needs it, for whoever leans into a climb. */
    private static final int SPARE = 2;
    /** How high the rail round a hole is, how thick, and how far apart two flights stand. */
    private static final double RAIL = 100;
    private static final double BAR = 5;
    private static final double APART = 20;

    /** How many flights there are: one fewer than the floors. */
    int count() {
        return levels.tops().size() - 1;
    }

    /** How many risers the flight from floor {@code flight} has. */
    public int risers(final int flight) {
        return (int) Math.ceil(rise(flight) / RISER - 1e-9);
    }

    private double rise(final int flight) {
        return levels.tops().get(flight + 1) - levels.tops().get(flight);
    }

    /** How high each riser of the flight from floor {@code flight} is. */
    double riser(final int flight) {
        return rise(flight) / risers(flight);
    }

    /** How far across the middle of the flight from floor {@code flight} is. */
    private double across(final int flight) {
        return stair.across() + flight * (stair.wide() + 2 * BAR + APART);
    }

    /** Where the floor over the flight from floor {@code flight} is left open, as the room the hole takes. */
    public Bounds hole(final int flight) {
        final double top = levels.tops().get(flight + 1);
        final int first = Math.max(0, (int) Math.floor((rise(flight) - Renovation.SLAB - CLEAR) / riser(flight))
                - SPARE);
        final double half = stair.wide() / 2;
        return box(across(flight) - half, across(flight) + half, top - Renovation.SLAB, top,
                stair.along() + first * stair.tread(), stair.along() + (risers(flight) - 1) * stair.tread());
    }

    /** Every tread of every flight, and the rails round each hole. */
    public List<Work> works() {
        final List<Work> all = new ArrayList<>();
        for (int flight = 0; flight < count(); flight++) {
            final double floor = levels.tops().get(flight);
            final double half = stair.wide() / 2;
            for (int step = 0; step + 1 < risers(flight); step++) {
                all.add(new Work("flight " + (flight + 1) + " tread " + (step + 1), new Panel(box(across(flight)
                        - half, across(flight) + half, floor, floor + (step + 1) * riser(flight), stair.along()
                        + step * stair.tread(), stair.along() + (step + 1) * stair.tread()), stone())));
            }
            final Bounds hole = hole(flight);
            final double top = hole.most().up();
            final String round = "the rail round the hole over flight " + (flight + 1);
            all.add(new Work(round + ", on its left", rail(hole.least().across() - BAR, hole.least().across(), top,
                    hole.least().along(), hole.most().along())));
            all.add(new Work(round + ", on its right", rail(hole.most().across(), hole.most().across() + BAR, top,
                    hole.least().along(), hole.most().along())));
            all.add(new Work(round + ", at its foot", rail(hole.least().across() - BAR, hole.most().across() + BAR,
                    top, hole.least().along() - BAR, hole.least().along())));
        }
        return all;
    }

    private Panel rail(final double x0, final double x1, final double top, final double z0, final double z1) {
        return new Panel(box(x0, x1, top, top + RAIL, z0, z1), new Cover(new Materials.BrushedSteel()));
    }

    private Cover stone() {
        return new Cover(new Materials.DressedStone());
    }

    private Bounds box(final double x0, final double x1, final double y0, final double y1, final double z0,
                       final double z1) {
        return new Bounds(new Spot(x0, y0, z0), new Spot(x1, y1, z1));
    }
}
