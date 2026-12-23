package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bake.Bake;
import com.example.fxsuite.vulkan.bake.BakeShelf;
import com.example.fxsuite.vulkan.bake.Baker;
import com.example.fxsuite.vulkan.bake.Baking;
import com.example.fxsuite.vulkan.bake.Kiln;
import com.example.fxsuite.vulkan.bake.Order;
import com.example.fxsuite.vulkan.bake.Stood;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Ground;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;

/**
 * What makes the sheets that far cells of a wood are drawn as. Everything of a cell that asks nothing of the card is
 * done on other threads: what is baked of it, whether that is kept, and, once there is a bake, its sheet. What is not
 * kept is baked on the card's own thread, a step at a time and one cell after another, as many steps to a frame as
 * there is time for ({@link #stepped}); so no frame waits for a bake, only for a step of one.
 */
final class WoodMaker implements AutoCloseable {

    private static final int THREADS = 3;

    /** A cell's sheet made and not yet on the card: its mesh, where that stands and the picture it wears. */
    record Made(Mesh mesh, Vec3 stands, Layers picture) {
    }

    /** A cell looked up: what is asked of the baker, and its pieces where no bake was kept, or else its sheet. */
    private record Found(WoodBake bake, Optional<Order> order, List<Stood> pieces, Optional<Made> made) {
    }

    private record Asked(Wooded cell, Future<Found> found) {
    }

    private record Finishing(Wooded cell, Future<Made> made) {
    }

    private final Baker baker;
    private final Kiln kiln;
    private final TreesFormed formed;
    private final WoodWorn worn;
    private final Surfaced surfaced = new Surfaced();
    private final int size;
    private final int across;
    private final ExecutorService workers;
    private final List<Asked> asked = new ArrayList<>();
    private final List<Finishing> finishing = new ArrayList<>();
    private Optional<Asked> baked = Optional.empty();
    private Baking baking;
    private int kept;
    private double spent;

    /** For bakes {@code size} points each way, worn as {@code worn} says by sheets {@code across} squares each way. */
    WoodMaker(final Card card, final TreesFormed formed, final WoodWorn worn, final int size, final int across) {
        this.baker = new Baker(card, new BakeShelf());
        this.kiln = new Kiln(card);
        this.formed = formed;
        this.worn = worn;
        this.size = size;
        this.across = across;
        this.workers = Executors.newFixedThreadPool(THREADS, task -> {
            final Thread thread = new Thread(task, "wood sheets");
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Where no bake of {@code cell} is kept, every look a bake may want made now: each takes some tenth of a second the
     * first time, which is for before anything is drawn and not for between two frames.
     */
    void warmed(final WoodCell cell) {
        if (baker.kept(new WoodBake(cell, formed, surfaced, worn).order(size)).isEmpty()) {
            Stream.of(Ground.values()).filter(ground -> ground != Ground.NOTHING).forEach(ground -> kiln.warmed(surfaced
                    .of((Material) ground.cover().material())));
            kiln.warmed(surfaced.of(new Materials.Render()));
        }
    }

    /** Begins a cell: looked up on another thread, and baked when its turn comes where no bake of it is kept. */
    void begun(final Wooded cell) {
        cell.asked(true);
        asked.add(new Asked(cell, workers.submit(() -> found(cell.cell()))));
    }

    /** How many cells are begun and not yet handed over. */
    int busy() {
        return asked.size() + finishing.size() + (baked.isPresent() ? 1 : 0);
    }

    private Found found(final WoodCell cell) {
        final WoodBake bake = new WoodBake(cell, formed, surfaced, worn);
        final Order order = bake.order(size);
        return baker.kept(order).map(had -> new Found(bake, Optional.empty(), List.of(), Optional.of(made(bake, had))))
                .orElseGet(() -> new Found(bake, Optional.of(order), bake.pieces(), Optional.empty()));
    }

    private Made made(final WoodBake bake, final Bake had) {
        final WoodSheet sheet = new WoodSheet(bake.cell(), across, bake.trees(), formed, had, bake.view());
        return new Made(sheet.formed(), sheet.stands(), worn.picture(had));
    }

    /** A cell whose sheet is made, and what was made; handed over once. */
    record Ready(Wooded cell, Made made) {
    }

    /** The nearest cell whose sheet is made, if any is: to be put on the card. */
    Optional<Ready> ready() {
        final Optional<Ready> done = finishing.stream().filter(one -> one.made().isDone()).findFirst().map(one -> {
            finishing.remove(one);
            return new Ready(one.cell(), had(one.made()));
        });
        if (done.isPresent()) {
            return done;
        }
        return asked.stream().filter(one -> one.found().isDone() && had(one.found()).made().isPresent()).findFirst()
                .map(one -> {
                    asked.remove(one);
                    kept++;
                    return new Ready(one.cell(), had(one.found()).made().orElseThrow());
                });
    }

    /**
     * One step more of the cell being baked, or of the next to be; on the card's thread, between frames. Whether there
     * was any to take.
     */
    boolean stepped() {
        if (baking == null) {
            baked = asked.stream().filter(one -> one.found().isDone() && had(one.found()).order().isPresent())
                    .findFirst();
            if (baked.isEmpty()) {
                return false;
            }
            asked.remove(baked.get());
            final Found of = had(baked.get().found());
            baking = baker.begun(of.order().orElseThrow(), of.pieces(), kiln);
        }
        final long began = System.nanoTime();
        final boolean more = baking.stepped();
        spent += (System.nanoTime() - began) / 1e6;
        if (!more) {
            final Baking done = baking;
            final Asked of = baked.orElseThrow();
            finishing.add(new Finishing(of.cell(), workers.submit((Callable<Made>) () -> made(had(of.found()).bake(),
                    baker.done(done)))));
            baking = null;
            baked = Optional.empty();
        }
        return true;
    }

    /** What was worked out on another thread, waited for if it is not done; or why it could not be. */
    private <T> T had(final Future<T> done) {
        try {
            return done.get();
        } catch (final InterruptedException stopped) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("stopped while a cell of a wood was worked out", stopped);
        } catch (final ExecutionException failed) {
            throw new IllegalStateException("a cell of a wood could not be worked out", failed.getCause());
        }
    }

    /** How the cells made so far came. */
    String said() {
        return String.format(Locale.ENGLISH, "%d baked now, each in %.0f ms of the card's thread, and %d found kept",
                baker.made(), spent / Math.max(1, baker.made()), kept);
    }

    @Override
    public void close() {
        workers.shutdownNow();
        if (baking != null) {
            baking.close();
            baking = null;
        }
        kiln.close();
    }
}
