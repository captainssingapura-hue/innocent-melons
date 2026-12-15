package melons.innocent.singapore.drive;

import com.example.fxsuite.avatar.sim.Block;
import com.example.fxsuite.avatar.sim.Land;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.avatar.sim.Pavement;
import com.example.fxsuite.avatar.sim.Terrain;
import com.example.fxsuite.avatar.sim.Volume;
import melons.innocent.road.tiles.Parapet;
import melons.innocent.road.tiles.Piece;
import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Shared;
import melons.innocent.road.tiles.Stretch;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What a car stands on: the roads near it, each piece solid from its underside to its surface, so it is driven on and
 * under alike, its parapets along it; and the flat ground they stand on, as wide as the island. Made when it is asked
 * for, on the thread that asks, and pieces lately made kept, so the ground is always there before the car is.
 */
final class Underfoot {

    /** How near the car a road is put under it, in centimetres. */
    static final double NEAR = 20_000;
    private static final int KEPT = 2_000;
    /** How far below the road a parapet goes. */
    private static final double DOWN = 30;
    /** How far the ground goes from the island's middle each way, and how far apart it is surveyed. */
    private static final double ISLAND = 3_000_000;
    private static final double SURVEYED = 100_000;

    private final Roads roads;
    private final Land ground = new Land(new Terrain("the flat of Singapore", ISLAND, SURVEYED, 0, 1,
            Terrain.Noise.NONE, List.of(), List.of()).survey(), List.of());
    private final Map<Stretch, Made> made = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(final Map.Entry<Stretch, Made> eldest) {
            return size() > KEPT;
        }
    };

    Underfoot(final Roads roads) {
        this.roads = roads;
    }

    /** What is solid round a place. */
    Obstacles at(final double x, final double z) {
        final List<Made> near = roads.near(x, z, NEAR).stream().map(stretch -> made.computeIfAbsent(stretch,
                this::made)).toList();
        return new Obstacles(near.stream().flatMap(piece -> piece.parapets().stream()).toList()).on(ground)
                .with(near.stream().map(Made::surface).toList(), Collections.nCopies(near.size(), 0));
    }

    private Made made(final Stretch stretch) {
        final Shared shared = roads.shared(stretch);
        return new Made(new Pavement(new Solid(shared)), roads.parapets(shared).stream().map(parapet -> new Block(
                parapet.x(), parapet.z(), Parapet.WIDE / 2, parapet.along() / 2, parapet.heading(), parapet.up() - DOWN,
                parapet.up() + Parapet.HIGH)).toList());
    }

    /**
     * A stretch of road as the engine knows it.
     *
     * @param surface  what is driven on
     * @param parapets what keeps a car on it
     */
    private record Made(Volume surface, List<Block> parapets) {
    }

    /**
     * A piece of road as the engine knows a pavement.
     *
     * @param shared it, with those it shares ground with
     */
    private record Solid(Shared shared) implements Pavement.Laid {

        @Override
        public double top(final double x, final double z) {
            return shared.top(x, z);
        }

        @Override
        public double underside(final double x, final double z) {
            return shared.underside(x, z);
        }

        @Override
        public Volume.Bounds bounds() {
            final Stretch.Box box = shared.piece().stretch().box();
            return new Volume.Bounds(box.x0(), box.x1(), box.z0(), box.z1());
        }

        @Override
        public double low() {
            final double lowest = shared.piece().lowest();
            return lowest > Piece.DECKED ? lowest - Piece.DEEP : 0;
        }

        @Override
        public double high() {
            return shared.piece().highest();
        }
    }
}
