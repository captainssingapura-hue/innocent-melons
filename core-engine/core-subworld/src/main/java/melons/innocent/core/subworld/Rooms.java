package melons.innocent.core.subworld;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.index.Levelled;
import melons.innocent.core.index.While;
import melons.innocent.core.motion.Spot;

import java.util.HashMap;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * The core's part between the index and a flying engine: whether there is room for a box, asked in two stages.
 * First the index, by the blocks every thing has at the finest level: what names nothing is clear, and most boxes
 * stop there. Then, of each sub-world named, the room its kind feeds an engine of this kind, which is made the first
 * time that sub-world is come to and kept. What is named and is no sub-world bars nothing.
 *
 * <p>The engine is handed only the answer; it sees neither the index nor any sub-world.
 */
public final class Rooms {

    /** How far within a box is asked about, in centimetres, so what it only touches the face of is not met. */
    private static final double HAIR = 0.01;

    private final Levelled index;
    private final Map<String, Inner> worlds;
    private final Paired<Room> paired;
    private final Leaf<?> engine;
    private final Map<String, Room> rooms = new HashMap<>();

    /** Room among {@code worlds}, which are entered in {@code index}, for an engine of kind {@code engine}. */
    public Rooms(final Levelled index, final Map<String, Inner> worlds, final Paired<Room> paired,
                 final Leaf<?> engine) {
        this.index = index;
        this.worlds = Map.copyOf(worlds);
        this.paired = paired;
        this.engine = engine;
    }

    /** Whether {@code box} is clear of every sub-world. */
    public boolean clear(final Bounds box) {
        return barring(box).isEmpty();
    }

    /** The sub-worlds that leave no room for {@code box}. */
    public SortedSet<String> barring(final Bounds box) {
        final Spot hair = new Spot(HAIR, HAIR, HAIR);
        final Bounds within = new Bounds(box.least().plus(hair), box.most().minus(hair));
        final SortedSet<String> barring = new TreeSet<>();
        for (final String name : index.within(within, index.mesh().finest(), new While(true))) {
            final Inner world = worlds.get(name);
            if (world != null && !room(world).clear(within)) {
                barring.add(name);
            }
        }
        return barring;
    }

    /** How many sub-worlds have had their room made. */
    public int made() {
        return rooms.size();
    }

    private Room room(final Inner world) {
        return rooms.computeIfAbsent(world.name(), name -> paired.of(world, engine).fed(world));
    }
}
