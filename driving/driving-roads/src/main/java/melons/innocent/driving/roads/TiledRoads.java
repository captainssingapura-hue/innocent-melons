package melons.innocent.driving.roads;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.road.spec.Padding;
import melons.innocent.road.tiles.Ground;
import melons.innocent.road.tiles.Key;
import melons.innocent.road.tiles.Roads;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The ground on the card, and the roads round the eye, in tiles: each made away from the thread of the card, the
 * nearest first, put on it for no more than so much of a frame, and taken off once it is well out of sight. On the
 * thread of the card only. Closed, its tiles, its looks and its threads are gone.
 */
final class TiledRoads implements AutoCloseable {

    /** How far off a road is drawn, and how much further off before it is taken off again, in centimetres. */
    static final double SEEN = 200_000;
    private static final double BACK = 50_000;
    /** How far the ground goes from the middle of the map each way. */
    private static final double FAR = 3_000_000;
    /** How far the eye goes before the tiles are looked over again. */
    private static final double MOVED = 2_500;
    /** How much of a frame is spent putting tiles on the card, at most, in nanoseconds. */
    private static final long PUTTING = 3_000_000;

    private final Card card;
    private final Laid laid;
    private final Roads roads;
    private final List<Key> all;
    private final Looks looks;
    private final GroundDrawn ground;
    private final TreesDrawn trees;
    private final ExecutorService makers = Executors.newFixedThreadPool(Math.clamp(Runtime.getRuntime()
            .availableProcessors() - 2, 1, 4), task -> {
                final Thread thread = new Thread(task, "road tiles");
                thread.setDaemon(true);
                return thread;
            });
    private final Map<Key, CompletableFuture<TileMade>> making = new HashMap<>();
    private final Map<Key, TileDrawn> drawn = new HashMap<>();
    private double atX = Double.NaN;
    private double atZ = Double.NaN;
    /** Whether a tile with trees on it has come or gone since they were last planted. */
    private boolean changed;

    TiledRoads(final Card card, final Laid laid, final Roads roads, final Padding.Cover land) {
        this.card = card;
        this.laid = laid;
        this.roads = roads;
        this.all = roads.tiles();
        this.looks = new Looks(card, laid, roads.furnished().courses(), land);
        GroundDrawn round = null;
        try {
            round = new GroundDrawn(card, laid, new Ground(roads, FAR));
            this.ground = round;
            this.trees = new TreesDrawn(card, laid, roads.furnished().trees().stream().map(name ->
                    new Grown(name).kind()).toList());
        } catch (final RuntimeException refused) {
            if (round != null) {
                round.close();
            }
            looks.close();
            throw refused;
        }
    }

    /** Made ready for a frame seen from a place: what is wanted asked for, what is made put on, the rest taken off. */
    void readied(final double x, final double z) {
        if (!(Math.hypot(x - atX, z - atZ) < MOVED)) {
            atX = x;
            atZ = z;
            all.stream().filter(tile -> tile.from(x, z) < SEEN && !drawn.containsKey(tile)
                    && !making.containsKey(tile)).sorted(Comparator.comparingDouble(tile -> tile.from(x, z)))
                    .forEach(tile -> making.put(tile, CompletableFuture.supplyAsync(() ->
                            new TileMade(roads, tile),
                            makers)));
            dropped(x, z);
        }
        put(x, z);
        if (changed) {
            trees.standing(drawn.values().stream().flatMap(tile -> tile.trees().stream()).toList());
            changed = false;
        }
    }

    private void dropped(final double x, final double z) {
        final Iterator<Map.Entry<Key, TileDrawn>> on = drawn.entrySet().iterator();
        while (on.hasNext()) {
            final Map.Entry<Key, TileDrawn> tile = on.next();
            if (tile.getKey().from(x, z) > SEEN + BACK) {
                changed |= !tile.getValue().trees().isEmpty();
                tile.getValue().close();
                on.remove();
            }
        }
        making.entrySet().removeIf(tile -> tile.getKey().from(x, z) > SEEN + BACK && tile.getValue().cancel(false));
    }

    private void put(final double x, final double z) {
        final long began = System.nanoTime();
        final List<Key> ready = making.entrySet().stream().filter(tile -> tile.getValue().isDone())
                .map(Map.Entry::getKey).sorted(Comparator.comparingDouble(tile -> tile.from(x, z))).toList();
        for (final Key tile : ready) {
            if (System.nanoTime() - began > PUTTING) {
                return;
            }
            final TileDrawn on = new TileDrawn(card, laid, making.remove(tile).join());
            drawn.put(tile, on);
            changed |= !on.trees().isEmpty();
        }
    }

    void drawn(final Pass pass, final Camera camera) {
        ground.drawn(pass, looks, camera);
        drawn.values().forEach(tile -> tile.drawn(pass, looks, camera));
        trees.drawn(pass, camera);
    }

    /** Whether everything wanted is on the card. */
    boolean settled() {
        return making.isEmpty();
    }

    /** How many tiles are on the card, and how many are still being made. */
    String said() {
        return drawn.size() + " tiles of road on the card, " + making.size() + " being made; " + trees.standing()
                + " trees";
    }

    @Override
    public void close() {
        makers.shutdownNow();
        drawn.values().forEach(TileDrawn::close);
        drawn.clear();
        trees.close();
        ground.close();
        looks.close();
    }
}
