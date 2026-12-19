package melons.innocent.driving.roads;

import com.example.fxsuite.avatar.sim.Block;
import com.example.fxsuite.avatar.sim.Land;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.avatar.sim.Pavement;
import com.example.fxsuite.avatar.sim.Terrain;
import com.example.fxsuite.avatar.sim.Volume;
import melons.innocent.plants.tree.Habit;
import melons.innocent.road.tiles.Avenue;
import melons.innocent.road.tiles.Barrier;
import melons.innocent.road.tiles.Sign;
import melons.innocent.road.tiles.Dug;
import melons.innocent.road.tiles.Piece;
import melons.innocent.road.tiles.Plate;
import melons.innocent.road.tiles.Portal;
import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Shared;
import melons.innocent.road.tiles.Stood;
import melons.innocent.road.tiles.Stretch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * What a car stands on: the roads near it, each piece solid from its underside to its surface, so it is driven on and
 * under alike, its barriers along it; and the flat ground they stand on, as wide as the map, open where they are dug
 * into it. Made when it is asked
 * for, on the thread that asks, and pieces lately made kept, so the ground is always there before the car is.
 */
public final class Underfoot {

    /** How near the car a road is put under it, in centimetres. */
    static final double NEAR = 20_000;
    private static final int KEPT = 2_000;
    /** How far below the road a barrier goes. */
    private static final double DOWN = 30;
    /** How far the ground goes from the middle of the map each way, and how far apart it is surveyed. */
    private static final double FAR = 3_000_000;
    private static final double SURVEYED = 100_000;

    private final Roads roads;
    private final Land ground;
    private final Map<Stretch, Made> made = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(final Map.Entry<Stretch, Made> eldest) {
            return size() > KEPT;
        }
    };

    public Underfoot(final Roads roads) {
        this.roads = roads;
        this.ground = new Land(new Terrain("the flat round the roads", FAR, SURVEYED, 0, 1, Terrain.Noise.NONE,
                List.of(), List.of()).survey(), List.of(new Opened(new Dug(roads))));
    }

    /** What is solid round a place. */
    public Obstacles at(final double x, final double z) {
        final List<Made> near = roads.near(x, z, NEAR).stream().map(stretch -> made.computeIfAbsent(stretch,
                this::made)).toList();
        final List<Volume> solid = Stream.concat(near.stream().flatMap(piece -> piece.solid().stream()), roads.plates(x,
                z, NEAR).stream().map(plate -> new Pavement(new Flat(plate)))).toList();
        final List<Block> blocks = new ArrayList<>(near.stream().flatMap(piece -> piece.blocks().stream()).toList());
        for (final Sign sign : roads.signs(x, z, NEAR)) {
            for (final double[] post : sign.posts()) {
                blocks.add(new Block(post[0], post[1], Sign.POST / 2, Sign.POST / 2, sign.heading(), sign.low(),
                        sign.top()));
            }
        }
        return new Obstacles(blocks).on(ground)
                .with(solid, Collections.nCopies(solid.size(), 0));
    }

    private Made made(final Stretch stretch) {
        final Shared shared = roads.shared(stretch);
        final List<Block> blocks = new ArrayList<>();
        for (final Barrier barrier : roads.barriers(shared)) {
            blocks.add(new Block(barrier.x(), barrier.z(), Barrier.WIDE / 2, barrier.along() / 2, barrier.heading(),
                    barrier.low() - DOWN, barrier.top()));
        }
        for (final Stood tree : new Avenue(roads, stretch.road(), roads.paddings(shared)).stood()) {
            final Habit habit = new Grown(tree.name()).kind().habit();
            blocks.add(new Block(tree.x(), tree.z(), habit.trunkThick(), habit.trunkThick(), 0, tree.up() - DOWN,
                    tree.up() + habit.trunkTall()));
        }
        for (final Portal portal : roads.portals(shared)) {
            blocks.add(new Block(portal.x(), portal.z(), portal.wide() / 2, Portal.THICK / 2, portal.heading(),
                    portal.low(), portal.high()));
        }
        final Volume surface = new Pavement(new Solid(shared));
        return new Made(shared.roofed() ? List.of(surface, new Pavement(new Roof(shared))) : List.of(surface), blocks);
    }

    /**
     * A stretch of road as the engine knows it.
     *
     * @param solid  what is driven on, and under
     * @param blocks what keeps a car on it
     */
    private record Made(List<Volume> solid, List<Block> blocks) {
    }

    /**
     * The ground as the engine knows it, opened where roads are dug into it: what is over a tunnel is a roof of its
     * own.
     */
    private record Opened(Dug dug) implements Land.Layer {

        @Override
        public double shape(final double x, final double z, final double under) {
            return dug.height(x, z, under);
        }

        @Override
        public boolean touches(final double minX, final double minZ, final double maxX, final double maxZ) {
            return dug.touches(minX, minZ, maxX, maxZ);
        }

        @Override
        public double deepest() {
            return -dug.lowest();
        }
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
            return new Boxed(shared).bounds();
        }

        @Override
        public double low() {
            return Math.min(0, shared.piece().lowest() - Piece.DEEP);
        }

        @Override
        public double high() {
            return shared.piece().highest();
        }
    }

    /** A junction as the engine knows it. */
    private record Flat(Plate plate) implements Pavement.Laid {

        @Override
        public double top(final double x, final double z) {
            return plate.top(x, z);
        }

        @Override
        public double underside(final double x, final double z) {
            return Double.isNaN(plate.top(x, z)) ? Double.NaN : plate.low();
        }

        @Override
        public Volume.Bounds bounds() {
            return new Volume.Bounds(plate.box().x0(), plate.box().x1(), plate.box().z0(), plate.box().z1());
        }

        @Override
        public double low() {
            return plate.low();
        }

        @Override
        public double high() {
            return plate.up();
        }
    }

    /** What is over a piece of road in a tunnel: its ceiling, and all the ground on it, level on top. */
    private record Roof(Shared shared) implements Pavement.Laid {

        @Override
        public double top(final double x, final double z) {
            return shared.cover(x, z);
        }

        @Override
        public double underside(final double x, final double z) {
            return shared.ceiling(x, z);
        }

        @Override
        public Volume.Bounds bounds() {
            return new Boxed(shared).bounds();
        }

        @Override
        public double low() {
            return shared.piece().lowest() + Shared.INSIDE;
        }

        @Override
        public double high() {
            return 0;
        }
    }

    /** The box round a piece, as the engine has one. */
    private record Boxed(Shared shared) {

        Volume.Bounds bounds() {
            final Stretch.Box box = shared.piece().stretch().box();
            return new Volume.Bounds(box.x0(), box.x1(), box.z0(), box.z1());
        }
    }
}
