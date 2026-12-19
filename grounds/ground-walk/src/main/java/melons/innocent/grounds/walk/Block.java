package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.render.Whole;
import melons.innocent.grounds.core.TileAt;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Future;

/**
 * One block of a land as the picture has it: a square of the land so many tiles each way, every layer of it, drawn
 * as one thing from far off; and the four blocks half its size it opens into as the eye nears. A block of one tile
 * each way opens into nothing: it is the land as it is. All a block's layers are one thing on the card, a mesh to each
 * kind of ground, so a block is a few draws however high it is stacked. What is put on the card is kept.
 */
final class Block {

    private final int times;
    private final double across;
    private final double along;
    private final double size;
    private final List<TileAt> layers = new ArrayList<>();
    private Optional<Whole> whole = Optional.empty();
    private Optional<Copies> copies = Optional.empty();
    private final List<Block> children = new ArrayList<>();
    private Optional<Future<BlockMaker.Worked>> working = Optional.empty();
    private boolean ready;
    private double away;

    /** A block {@code times} as large as a tile, its least corner at ({@code across}, {@code along}). */
    Block(final int times, final double across, final double along, final double size) {
        this.times = times;
        this.across = across;
        this.along = along;
        this.size = size;
    }

    int times() {
        return times;
    }

    double size() {
        return size;
    }

    /** Where each layer of it is, in its own size's stack, the lowest first. */
    List<TileAt> layers() {
        return layers;
    }

    /** What is on the card for it, all its layers as one, once made; nothing where it has nothing to draw. */
    Optional<Whole> whole() {
        return whole;
    }

    Optional<Copies> copies() {
        return copies;
    }

    List<Block> children() {
        return children;
    }

    boolean ready() {
        return ready;
    }

    /** What is being worked out for it on another thread, if it has been asked for and is not yet on the card. */
    Optional<Future<BlockMaker.Worked>> working() {
        return working;
    }

    void working(final Future<BlockMaker.Worked> begun) {
        this.working = Optional.of(begun);
    }

    void made(final Optional<Whole> now, final Copies placed) {
        this.working = Optional.empty();
        this.whole = now;
        this.copies = Optional.of(placed);
        this.ready = true;
    }

    double away() {
        return away;
    }

    /**
     * Reckons how far it is, over the ground, from the nearer of two spots: where the eye is and where it will soon
     * be. Nothing, where either is within it.
     */
    void seenFrom(final double x, final double z, final double soonX, final double soonZ) {
        this.away = Math.min(from(x, z), from(soonX, soonZ));
    }

    private double from(final double x, final double z) {
        final double dx = Math.max(Math.max(across - x, 0), x - across - size);
        final double dz = Math.max(Math.max(along - z, 0), z - along - size);
        return Math.hypot(dx, dz);
    }
}
