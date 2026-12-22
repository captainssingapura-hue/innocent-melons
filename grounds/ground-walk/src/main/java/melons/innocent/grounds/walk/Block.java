package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.render.Whole;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.TileAt;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Future;
import java.util.function.Consumer;
import java.util.function.DoubleBinaryOperator;

/**
 * One block of a land as the picture has it: a square of the land so many tiles each way, every layer of it, drawn
 * as one thing from far off; and the four blocks half its size it opens into as the eye nears. A block of one tile
 * each way is the land as it is; where the land is made finer than its points it opens on into tiles halved each way,
 * found only when the eye comes near and let go when it has gone far. All a block's layers are one thing on the card,
 * a mesh to each kind of ground, so a block is a few draws however high it is stacked. What is put on the card is
 * kept, as long as the block is.
 */
final class Block {

    private final int times;
    private final int finer;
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
    /**
     * How many times a long lens brings the land nearer, as {@code -Dland.lens=} says: one unless said. A block opens
     * by how far off it is, which is right for the walks' own view; a film through a long lens says how much nearer
     * its land is to be taken, until a block opens by what the camera itself sees.
     */
    private final double lens = Math.max(1, Double.parseDouble(System.getProperty("land.lens", "1")));

    /** A block {@code times} as large as a tile, its least corner at ({@code across}, {@code along}). */
    Block(final int times, final double across, final double along, final double size) {
        this(times, 0, across, along, size);
    }

    /**
     * A block {@code times} as large as a tile, or, where that is one, a tile halved {@code finer} times each way,
     * its least corner at ({@code across}, {@code along}).
     */
    Block(final int times, final int finer, final double across, final double along, final double size) {
        this.times = times;
        this.finer = finer;
        this.across = across;
        this.along = along;
        this.size = size;
    }

    int times() {
        return times;
    }

    /** How many times a tile was halved for it: nothing, for a tile and for any block larger. */
    int finer() {
        return finer;
    }

    double across() {
        return across;
    }

    double along() {
        return along;
    }

    /** Has where each of its layers is said: for a block finer than a tile, found only when it is worked out. */
    void laid(final List<TileAt> found) {
        if (layers.isEmpty()) {
            layers.addAll(found);
        }
    }

    /** Lets go of all it opens into, and all that is on the card for them; they are made again if asked again. */
    void unopened(final Consumer<Block> closed) {
        children.forEach(closed);
        children.clear();
    }

    /** Whether it, or anything it opens into, is being worked out now. */
    boolean busy() {
        return working.isPresent() || children.stream().anyMatch(Block::busy);
    }

    /**
     * Reckons how far it is from the nearer of two spots, the eye and where it will soon be, over the ground and
     * up: how far up each is over {@code ground} where it is nearest. For blocks finer than a tile, whose opening
     * goes by how near the eye truly is.
     */
    void seenAbove(final Spot eye, final Spot soon,
                   final DoubleBinaryOperator ground) {
        this.away = Math.min(from(eye, ground), from(soon, ground));
    }

    private double from(final Spot spot,
                        final DoubleBinaryOperator ground) {
        final double x = Math.clamp(spot.across(), across, across + size);
        final double z = Math.clamp(spot.along(), along, along + size);
        return Math.hypot(Math.hypot(x - spot.across(), z - spot.along()), Math.max(0, spot.up()
                - ground.applyAsDouble(x, z)));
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
        return away / lens;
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
