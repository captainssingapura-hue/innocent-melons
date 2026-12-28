package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.visibility.Columns;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Stack;
import melons.innocent.grounds.core.TileAt;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
     * it is surely solid.
     */
    record Worked(Whole.Prepared prepared, Spot base, List<TileAt> layers, Columns solid, long covering) {
    }

    /** The land as it is covered now, and how many times it has been covered otherwise. */
    private record Covered(Stacked land, long times) {
    }

    private final Card card;
    private final Laid laid;
    private final AtomicReference<Covered> covered;
    private final Meshed meshed;
    private final Map<Cover, Looked> looked = new HashMap<>();
    private final AtomicLong worked = new AtomicLong();
    private final List<Block> working = new ArrayList<>();
    private final ExecutorService workers;
    private int made;
    private long sent;
    private double longest;
    private String slowest = "none";

    BlockMaker(final Card card, final Laid laid, final Stacked land, final Meshed meshed) {
        this.card = card;
        this.laid = laid;
        this.covered = new AtomicReference<>(new Covered(land, 0));
        this.meshed = meshed;
        // every look a land may want, asked of the card now, so nothing is asked of it from another thread
        for (final Ground ground : Ground.values()) {
            if (ground != Ground.NOTHING) {
                looked.put(ground.cover(), meshed.piece(ground.cover(), new Forming(new Vec3(0, 0, 0)).formed())
                        .look());
            }
        }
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
        covered.updateAndGet(was -> new Covered(other, was.times() + 1));
    }

    /** Whether a block on the card is of the land as it is covered now. */
    boolean current(final Block block) {
        return block.covering() == covered.get().times();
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
        final Stacked land = now.land();
        final Relief finer = land.relief().finer(block.finer());
        final Stack stack = block.finer() > 0 ? new Stack(finer) : land.blocks(block.times());
        // a block finer than a tile is found only now: those of its layers the surface, or its skirts, are in
        final List<TileAt> layers = block.finer() > 0 ? stack.near((int) Math.round((block.across()
                + finer.side() / 2) / block.size()), (int) Math.round((block.along() + finer.deep() / 2)
                / block.size()), finer.tile()) : block.layers();
        final Spot base = stack.corner(layers.getFirst());
        final Map<Cover, List<Patch>> grounds = new LinkedHashMap<>();
        for (final TileAt at : layers) {
            final Spot raised = new Spot(0, stack.corner(at).up() - base.up(), 0);
            for (final Sheet sheet : (block.finer() > 0 ? land.faces(at, finer) : land.faces(at, block.times()))
                    .sheets()) {
                final List<Patch> all = grounds.computeIfAbsent(sheet.cover(), cover -> new ArrayList<>());
                sheet.patches().forEach(patch -> all.add(new Patch(patch.corners().stream().map(corner ->
                        corner.plus(raised)).toList(), patch.facings())));
            }
        }
        final List<Whole.Piece> pieces = new ArrayList<>();
        grounds.forEach((cover, patches) -> {
            if (!patches.isEmpty()) {
                pieces.add(new Whole.Piece(looked.get(cover), new Vec3(cover.red(), cover.green(), cover.blue()),
                        meshed.formed(new Sheet(patches, cover)), new Mat4()));
            }
        });
        final Worked done = new Worked(new Whole.Prepared(pieces), base, List.copyOf(layers), solid(block, base,
                grounds), now.times());
        worked.addAndGet(System.nanoTime() - began);
        return done;
    }

    /** How high a block is surely solid: as its surface lies seen from above, but for what of it is seen through. */
    private Columns solid(final Block block, final Spot base, final Map<Cover, List<Patch>> grounds) {
        final Columns solid = new Columns(block.across(), block.along(), block.size());
        grounds.forEach((cover, patches) -> {
            if (!looked.get(cover).seenThrough()) {
                for (final Patch patch : patches) {
                    if (patch.facings().stream().anyMatch(way -> way.up() > 0)) {
                        solid.covered(base, patch.corners());
                    }
                }
            }
        });
        return solid;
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
                new Vec3(base.across(), base.up(), base.along()))))), done.solid(), done.covering());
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
                / Math.max(1, made), slowest);
    }

    @Override
    public void close() {
        workers.shutdownNow();
    }
}
