package melons.innocent.grounds.walk;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Stack;
import melons.innocent.grounds.core.TileAt;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Future;
import java.util.function.Predicate;

/**
 * Stacked land on the card, as a tree of blocks, as a building is one block from far off and opens into its storeys
 * near to. The whole land is a few large blocks, each the land's own shape had coarsely; a block opens into the four
 * half its size where the eye is within a few of its widths, down to the tiles as they are. A block is drawn itself
 * until all four it opens into are on the card, so no hole opens; they are put there a few a picture, the nearest
 * first. Only the picture is so: what is met is always the tiles.
 */
public final class LandPlace implements Place {

    /** How long blocks are put on the card for in one picture, at most, milliseconds; one is always put. */
    private static final double A_PICTURE = 2;
    /** How many blocks are worked out at once on other threads. */
    private static final int AT_ONCE = 12;
    /** How far ahead of the eye blocks are made ready, seconds of its going. */
    private static final double AHEAD = 2.5;
    /** A block opens where the eye is within so many of its widths, or so near whatever its width, centimetres. */
    private static final double WIDTHS = 2;
    private static final double NEAR = 300_000;

    private final List<Block> roots = new ArrayList<>();
    private final List<Block> shown = new ArrayList<>();
    private final Optional<Engines> walking;
    private final Optional<Edge> edge;
    private PeakSigns peaks;
    private final Dial figure = new Dial("The figure", List.of("the bot", "the robot dog"),
            "dog".equals(System.getProperty("pitch.figure", "bot")) ? 1 : 0);
    private final Stacked land;
    private final Card card;
    private final Laid laid;
    private final String what;
    private Predicate<String> only = name -> true;
    private Looks looks;
    private final List<Block> working = new ArrayList<>();
    private BlockMaker maker;
    private Optional<Motion> moving = Optional.empty();
    private boolean settled;

    public LandPlace(final Card card, final Laid laid, final Stacked land, final Optional<Engines> walking) {
        this(card, laid, land, walking, String.format("a basin, a plateau %.0f m up, a valley between",
                land.relief().high() / 100));
    }

    /** As the other, saying of the land {@code what} it is. */
    public LandPlace(final Card card, final Laid laid, final Stacked land, final Optional<Engines> walking,
                     final String what) {
        this(card, laid, land, walking, what, Optional.empty());
    }

    /** As the other, with the land's {@code edge} where it has one: its list in the window, and told each picture. */
    public LandPlace(final Card card, final Laid laid, final Stacked land, final Optional<Engines> walking,
                     final String what, final Optional<Edge> edge) {
        this(card, laid, land, walking, what, edge, new Called());
    }

    /** As the other, its peaks' signs saying what {@code called} has them called and how high over the sea. */
    public LandPlace(final Card card, final Laid laid, final Stacked land, final Optional<Engines> walking,
                     final String what, final Optional<Edge> edge, final Called called) {
        this.walking = walking;
        this.edge = edge;
        this.land = land;
        this.card = card;
        this.laid = laid;
        this.what = what;
        try {
            looks = new Looks(card, laid);
            maker = new BlockMaker(card, laid, land, new Meshed(looks, new Surfaced()));
            // the largest blocks that fit the land a whole number of times each way, and all they open into
            int times = 1;
            while (whole(land.stack().across(), 2 * times) && whole(land.stack().along(), 2 * times)) {
                times *= 2;
            }
            roots.addAll(blocks(times).values());
            // worked out beside each other on other threads, and put on the card here
            final List<Future<BlockMaker.Worked>> begun = roots.stream().map(maker::begun).toList();
            for (int root = 0; root < begun.size(); root++) {
                maker.put(roots.get(root), maker.had(begun.get(root)));
            }
            peaks = new PeakSigns(card, laid, new Peaks(land.relief(), called.naming()), called.datum(),
                    land.umbrella().bounds().most().up());
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    private boolean whole(final int tiles, final int times) {
        return tiles % times == 0;
    }

    /** Every block {@code times} as large as a tile, by its column and row, each with the blocks it opens into. */
    private Map<Long, Block> blocks(final int times) {
        final Stack stack = land.blocks(times);
        final double size = land.relief().tile() * times;
        final Map<Long, Block> smaller = times > 1 ? blocks(times / 2) : Map.of();
        final Map<Long, Block> all = new HashMap<>();
        for (final TileAt at : stack.tiles()) {
            final Spot corner = stack.corner(at);
            final Block block = all.computeIfAbsent(key(at.column(), at.row()), key -> {
                final Block one = new Block(times, corner.across(), corner.along(), size);
                for (int child = 0; child < 4 && times > 1; child++) {
                    one.children().add(smaller.get(key(2 * at.column() + child % 2, 2 * at.row() + child / 2)));
                }
                return one;
            });
            block.layers().add(at);
        }
        return all;
    }

    private long key(final int column, final int row) {
        return (long) column << 32 | row;
    }

    /** Has only the tiles drawn whose names pass; every tile, unless said. Blocks larger than a tile always are. */
    public void only(final Predicate<String> passes) {
        this.only = passes;
    }

    private boolean passes(final Block block) {
        return block.times() > 1 || block.layers().stream().anyMatch(at -> only.test(at.toString()));
    }

    /** How many blocks have anything to draw, and how many of them are drawn now. */
    public String drawing() {
        final long all = shown.stream().filter(block -> block.whole().isPresent()).count();
        final long drawn = shown.stream().filter(block -> block.whole().isPresent() && passes(block)).count();
        return drawn + " of " + all;
    }

    @Override
    public Obstacles inTheWay() {
        return Obstacles.NONE;
    }

    @Override
    public boolean onTheFlat() {
        return false;
    }

    @Override
    public String said() {
        final Map<Integer, Integer> sizes = new java.util.TreeMap<>();
        long triangles = 0;
        long draws = 0;
        for (final Block block : shown) {
            sizes.merge(block.times(), 1, Integer::sum);
            triangles += block.whole().map(Whole::triangles).orElse(0);
            draws += block.whole().map(Whole::draws).orElse(0);
        }
        final StringBuilder blocks = new StringBuilder();
        sizes.forEach((times, count) -> blocks.append(String.format(" %d of %.1f km,", count, times
                * land.relief().tile() / 100_000)));
        return String.format("land %.1f km by %.1f km, %d tiles of %.0f m to walk on; drawn as%s in %d draws, %d"
                + " triangles; %s, %d being worked out: %s", land.relief().side() / 100_000,
                land.relief().deep() / 100_000, land.tiles().size(), land.relief().tile() / 100, blocks, draws,
                triangles, maker.said(), working.size(), what);
    }

    @Override
    public List<Dial> dials() {
        final List<Dial> dials = new ArrayList<>(walking.isPresent() ? List.of(figure) : List.of());
        edge.ifPresent(one -> dials.add(one.dial()));
        dials.add(peaks.dial());
        return dials;
    }

    /** Told how its observer moves, so blocks are ready where the eye is going before it is there. */
    @Override
    public void moving(final Motion observer) {
        this.moving = Optional.of(observer);
    }

    @Override
    public void readied(final Camera camera) {
        walking.ifPresent(engines -> engines.chosen(figure.step()));
        edge.ifPresent(Edge::told);
        peaks.from(camera.eye());
        shown.clear();
        final Spot soon = moving.map(observer -> observer.ahead(AHEAD)).orElse(new Spot(camera.eye().x(), 0,
                camera.eye().z()));
        final List<Block> wanted = new ArrayList<>();
        roots.forEach(root -> looked(root, camera.eye(), soon, wanted));
        settled = wanted.isEmpty() && working.isEmpty();
        // worked out on other threads, the nearest first, so many at once and no more
        wanted.sort(Comparator.comparingDouble(Block::away));
        for (final Block block : wanted) {
            if (working.size() < AT_ONCE && block.working().isEmpty()) {
                block.working(maker.begun(block));
                working.add(block);
            }
        }
        // and put on the card as they are done, the nearest first, for a little of each picture and no longer
        final long began = System.nanoTime();
        working.sort(Comparator.comparingDouble(Block::away));
        boolean put = false;
        for (final Block block : List.copyOf(working)) {
            final Future<BlockMaker.Worked> done = block.working().orElseThrow();
            if (done.isDone() && (!put || (System.nanoTime() - began) / 1e6 < A_PICTURE)) {
                maker.put(block, maker.had(done));
                working.remove(block);
                put = true;
            }
        }
    }

    /** Settles whether a block is drawn itself or as what it opens into, and what is wanted on the card for that. */
    private void looked(final Block block, final Vec3 eye, final Spot soon, final List<Block> wanted) {
        block.seenFrom(eye.x(), eye.z(), soon.across(), soon.along());
        final boolean open = !block.children().isEmpty() && block.away() < Math.max(WIDTHS * block.size(), NEAR);
        if (open && block.children().stream().allMatch(Block::ready)) {
            block.children().forEach(child -> looked(child, eye, soon, wanted));
        } else {
            shown.add(block);
            if (open) {
                for (final Block child : block.children()) {
                    if (!child.ready()) {
                        child.seenFrom(eye.x(), eye.z(), soon.across(), soon.along());
                        wanted.add(child);
                    }
                }
            }
        }
    }

    /** Whether every block is open as far as it is wanted: a film waits for it. */
    @Override
    public boolean settled() {
        return settled;
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        for (final Block block : shown) {
            if (passes(block)) {
                block.whole().ifPresent(whole -> whole.drawn(pass, camera, block.copies().orElseThrow()));
            }
        }
    }

    /** The signs over its peaks: aids to whoever looks, laid over the finished picture and no part of the land. */
    @Override
    public void laidOver(final Pass pass, final Camera camera) {
        peaks.drawn(pass, camera);
    }

    private void closed(final Block block) {
        block.whole().ifPresent(Whole::close);
        block.copies().ifPresent(copies -> copies.close());
        block.children().forEach(this::closed);
    }

    @Override
    public void close() {
        if (peaks != null) {
            peaks.close();
            peaks = null;
        }
        if (maker != null) {
            maker.close();
            maker = null;
        }
        working.clear();
        roots.forEach(this::closed);
        roots.clear();
        shown.clear();
        if (looks != null) {
            looks.close();
            looks = null;
        }
    }
}
