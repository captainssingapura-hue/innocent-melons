package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Which of a land's blocks are drawn now. A block opens into the four half its size where the eye is within a few of
 * its widths, and is drawn itself until all four are on the card, so no hole opens; and what is not on the card yet, or
 * is there of a land that is covered otherwise now, is wanted.
 */
final class OpenedBlocks implements AutoCloseable {

    /** A block opens where the eye is within so many of its widths, or so near whatever its width, centimetres. */
    private static final double WIDTHS = 2;
    private static final double NEAR = 300_000;

    private final List<Block> roots;
    private final BlockMaker maker;
    private final Finer finer;
    private final List<Block> shown = new ArrayList<>();
    private final List<Block> visited = new ArrayList<>();
    private Predicate<String> only = name -> true;

    /** Of the land whose largest blocks are {@code roots}. */
    OpenedBlocks(final List<Block> roots, final BlockMaker maker, final Finer finer) {
        this.roots = List.copyOf(roots);
        this.maker = maker;
        this.finer = finer;
    }

    /** Those drawn. */
    List<Block> shown() {
        return shown;
    }

    /** Those drawn and all that were opened to come to them: whichever of them bears trees has them drawn. */
    List<Block> visited() {
        return visited;
    }

    /** Has only the tiles pass whose names do; every tile, unless said. */
    void only(final Predicate<String> passes) {
        this.only = passes;
    }

    /** Whether a block is one to be drawn: any larger than a tile is. */
    boolean passes(final Block block) {
        return block.times() > 1 || block.finer() > 0 || block.layers().stream().anyMatch(at -> only.test(
                at.toString()));
    }

    /** How many blocks have anything to draw, and how many of them are drawn now. */
    String drawing() {
        final long all = shown.stream().filter(block -> block.whole().isPresent()).count();
        final long drawn = shown.stream().filter(block -> block.whole().isPresent() && passes(block)).count();
        return drawn + " of " + all;
    }

    /** Settled anew for an eye that will soon be elsewhere: what is wanted on the card for it. */
    List<Block> seen(final Vec3 eye, final Spot soon) {
        shown.clear();
        visited.clear();
        final List<Block> wanted = new ArrayList<>();
        roots.forEach(root -> looked(root, eye, soon, wanted));
        return wanted;
    }

    /** Settles whether a block is drawn itself or as what it opens into, and what is wanted on the card for that. */
    private void looked(final Block block, final Vec3 eye, final Spot soon, final List<Block> wanted) {
        block.seenFrom(eye.x(), eye.z(), soon.across(), soon.along());
        // whether it is drawn itself or as what it opens into, its trees are drawn
        visited.add(block);
        final Spot at = new Spot(eye.x(), eye.y(), eye.z());
        final boolean open = block.times() == 1 ? finer.opens(block, at, soon, maker.seen()) : !block.children()
                .isEmpty() && block.away() < Math.max(WIDTHS * block.size(), NEAR);
        if (open && block.children().stream().allMatch(Block::ready)) {
            if (maker.bearsOthers(block)) {
                wanted.add(block);
            }
            block.children().forEach(child -> looked(child, eye, soon, wanted));
        } else {
            shown.add(block);
            if (!maker.current(block)) {
                wanted.add(block);
            }
            if (open) {
                for (final Block child : block.children()) {
                    if (!child.ready()) {
                        if (child.finer() > 0) {
                            finer.seen(child, at, soon);
                        } else {
                            child.seenFrom(eye.x(), eye.z(), soon.across(), soon.along());
                        }
                        wanted.add(child);
                    }
                }
            } else {
                finer.released(block, maker.seen(), this::closed);
            }
        }
    }

    private void closed(final Block block) {
        block.closed();
        block.children().forEach(this::closed);
    }

    @Override
    public void close() {
        roots.forEach(this::closed);
        shown.clear();
        visited.clear();
    }
}
