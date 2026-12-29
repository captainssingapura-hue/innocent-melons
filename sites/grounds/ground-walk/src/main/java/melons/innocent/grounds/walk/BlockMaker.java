package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.visibility.Columns;
import melons.innocent.grounds.core.Ground;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.grounds.core.Stack;
import melons.innocent.grounds.core.TileAt;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * What makes a land's blocks for the picture, in two steps kept apart. A block is worked out on another thread: its
 * surface, its faces, its meshes and their joining, none of which asks the card anything. Then it is put on the card
 * by the card's own thread, which is all that thread does for it. So a picture never waits for a block to be worked
 * out, only for one to be put there.
 */
final class BlockMaker implements AutoCloseable {

    /** How many threads work blocks out, and how many blocks are worked out at once. */
    private static final int THREADS = 3;
    private static final int AT_ONCE = 12;
    /** How long blocks are put on the card for in one picture, at most, milliseconds; one is always put. */
    private static final double A_PICTURE = 2;

    /**
     * A block worked out and not yet on the card: what it is drawn as, where its frame stands, its layers, and how high
     * it is surely solid; and where the trees it carries stand.
     */
    record Worked(Whole.Prepared prepared, Spot base, List<TileAt> layers, Columns solid,
                  Map<Growing, List<Mat4>> trees, long covering) {
    }

    /** The land as it is seen now, how many times that has changed, and whether far off it wears its picture. */
    private record Covered(Sighted seen, long times, boolean far) {

        private Stacked land() {
            return seen.land();
        }
    }

    private final Card card;
    private final Laid laid;
    private final AtomicReference<Covered> covered;
    private final FarGround far;
    private final Dressed dressed;
    private final Stands stands;
    private final double least;
    private int halvings;
    private final AtomicLong worked = new AtomicLong();
    private final List<Block> working = new ArrayList<>();
    private final ExecutorService workers;
    private int made;
    private long sent;
    private double longest;
    private String slowest = "none";

    /** For {@code land} drawn so many halvings finer than its points near the eye. */
    BlockMaker(final Card card, final Laid laid, final Stacked land, final Meshed meshed, final int halvings) {
        this.card = card;
        this.laid = laid;
        this.far = new FarGround(card, laid, land);
        this.least = far.least(land);
        this.halvings = halvings;
        this.covered = new AtomicReference<>(new Covered(new Sighted(land, least, halvings), 0, false));
        this.stands = new Stands(card, laid);
        covered.get().seen().tops().ifPresent(tops -> stands.readied());
        // every look a land may want is asked of the card now, so nothing is asked of it from another thread
        this.dressed = new Dressed(meshed, far);
        this.workers = Executors.newFixedThreadPool(THREADS, task -> {
            final Thread thread = new Thread(task, "land blocks");
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Has the blocks a picture wants worked out on other threads, the nearest first, so many at once and no more; and
     * puts what is done on the card, the nearest first, for a little of each picture and no longer.
     */
    void wanted(final List<Block> wanted) {
        wanted.sort(Comparator.comparingDouble(Block::away));
        for (final Block block : wanted) {
            if (working.size() < AT_ONCE && block.working().isEmpty()) {
                block.working(begun(block));
                working.add(block);
            }
        }
        final long began = System.nanoTime();
        working.sort(Comparator.comparingDouble(Block::away));
        boolean put = false;
        for (final Block block : List.copyOf(working)) {
            final Future<Worked> done = block.working().orElseThrow();
            if (done.isDone() && (!put || (System.nanoTime() - began) / 1e6 < A_PICTURE)) {
                put(block, had(done));
                working.remove(block);
                put = true;
            }
        }
    }

    /** Has the land {@code other} from now on, the same shape covered otherwise: every block is to be made again. */
    void covered(final Stacked other) {
        covered.updateAndGet(was -> new Covered(new Sighted(other, least, halvings), was.times() + 1, was
                .far()));
    }

    /** How the land's ground is coloured far off. */
    FarGround far() {
        return far;
    }

    /** The land as it is seen now. */
    Sighted seen() {
        return covered.get().seen();
    }

    /** What draws the trees its blocks carry. */
    Stands stands() {
        return stands;
    }

    /**
     * Has the ground far off looked to, the land being drawn {@code now} halvings finer than its points near the eye:
     * where any of it is to be drawn otherwise from now on, every block is made again.
     */
    void tended(final int now) {
        final Covered was = covered.get();
        final boolean worn = far.tended(was.land());
        final Sighted seen = now == halvings ? was.seen() : new Sighted(was.land(), least, now);
        halvings = now;
        if (worn != was.far() || seen.tops().isPresent() != was.seen().tops().isPresent()) {
            covered.set(new Covered(seen, was.times() + 1, worn));
        }
    }

    /** Whether a block on the card is of the land as it is covered now. */
    boolean current(final Block block) {
        return block.covering() == covered.get().times();
    }

    /** Whether the trees a block carries, drawn itself or not, are not those of the land as it is seen now. */
    boolean bearsOthers(final Block block) {
        return !current(block) && (block.stand().isPresent() || covered.get().seen().planted(block).isPresent());
    }

    /** How many blocks are being worked out, or wait to be put on the card. */
    int busy() {
        return working.size();
    }

    /** Begins working a block out on another thread. */
    Future<Worked> begun(final Block block) {
        return workers.submit(() -> worked(block));
    }

    /**
     * A block worked out: the faces of all its layers together, in the frame of its lowest, a mesh to each kind of
     * ground. It asks nothing of the card, so it is done on another thread.
     */
    Worked worked(final Block block) {
        final long began = System.nanoTime();
        final Covered now = covered.get();
        final Stacked land = now.seen().of(block);
        final List<TileAt> layers = now.seen().layers(block);
        final Spot base = new Stack(now.seen().shape(block)).corner(layers.getFirst());
        final Map<Cover, List<Patch>> grounds = now.seen().grounds(block, layers, base);
        final Columns solid = dressed.solid(block, base, grounds);
        final List<Patch> verge = now.seen().verge(block, base);
        if (!verge.isEmpty()) {
            grounds.computeIfAbsent(Ground.FOREST.cover(), cover -> new ArrayList<>()).addAll(verge);
        }
        final List<Whole.Piece> pieces = now.far() && now.seen().far(block) ? dressed.far(grounds, land, base) : dressed
                .near(grounds);
        final Map<Growing, List<Mat4>> trees = now.seen().planted(block).map(woods -> stands.standing(land.relief(),
                woods, block)).orElse(Map.of());
        final Worked done = new Worked(new Whole.Prepared(pieces), base, List.copyOf(layers), solid, trees,
                now.times());
        worked.addAndGet(System.nanoTime() - began);
        return done;
    }

    /**
     * Puts a block that has been worked out on the card. Every block stands for rays, the far ones too: a far
     * mountain casts its shadow, and shows in whatever mirrors it.
     */
    void put(final Block block, final Worked done) {
        final long began = System.nanoTime();
        final Spot base = done.base();
        block.laid(done.layers());
        block.made(done.prepared().triangles() == 0 ? Optional.empty() : Optional.of(new Whole(card, laid,
                done.prepared(), true)), card.copies(laid, 1).filled(List.of(laid.copied(new Mat4(
                new Vec3(base.across(), base.up(), base.along()))))), done.solid(), stands.put(done.trees(), block), done
                        .covering());
        made++;
        final long took = System.nanoTime() - began;
        sent += took;
        if (took / 1e6 > longest) {
            longest = took / 1e6;
            slowest = String.format("%.1f ms, a block of %.0f km with %d triangles, the %dth made", longest,
                    block.size() / 100_000, done.prepared().triangles(), made);
        }
    }

    /** What was worked out on another thread, or why it could not be. */
    Worked had(final Future<Worked> done) {
        try {
            return done.get();
        } catch (final InterruptedException stopped) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("stopped while a block of land was worked out", stopped);
        } catch (final ExecutionException failed) {
            throw new IllegalStateException("a block of land could not be worked out", failed.getCause());
        }
    }

    /** How many blocks have been made, and how long each step took. */
    String said() {
        return String.format("%d blocks made so far, each worked out in %.1f ms on other threads and put on the card in"
                + " %.1f ms (the slowest %s)", made, worked.get() / 1e6 / Math.max(1, made), sent / 1e6
                / Math.max(1, made), slowest) + far.said();
    }

    @Override
    public void close() {
        workers.shutdownNow();
        stands.close();
        far.close();
    }
}
