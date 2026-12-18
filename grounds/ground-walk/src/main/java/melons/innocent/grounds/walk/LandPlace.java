package melons.innocent.grounds.walk;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Stack;
import melons.innocent.grounds.core.TileAt;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Stacked land on the card, as a tree of blocks, as a building is one block from far off and opens into its storeys
 * near to. The whole land is a few large blocks, each the land's own shape had coarsely; a block opens into the four
 * half its size where the eye is within a few of its widths, down to the tiles as they are. A block is drawn itself
 * until all four it opens into are on the card, so no hole opens; they are put there a few a picture, the nearest
 * first. Only the picture is so: what is met is always the tiles.
 */
public final class LandPlace implements Place {

    /** How many blocks are put on the card in one picture, at most. */
    private static final int A_PICTURE = 3;
    /** A block opens where the eye is within so many of its widths, or so near whatever its width, centimetres. */
    private static final double WIDTHS = 2;
    private static final double NEAR = 300_000;

    private final List<Block> roots = new ArrayList<>();
    private final List<Block> shown = new ArrayList<>();
    private final Optional<Engines> walking;
    private final Dial figure = new Dial("The figure", List.of("the bot", "the robot dog"),
            "dog".equals(System.getProperty("pitch.figure", "bot")) ? 1 : 0);
    private final Stacked land;
    private final Card card;
    private final Laid laid;
    private final String what;
    private Predicate<String> only = name -> true;
    private Meshed meshed;
    private Looks looks;
    private boolean settled;
    private int made;

    public LandPlace(final Card card, final Laid laid, final Stacked land, final Optional<Engines> walking) {
        this(card, laid, land, walking, String.format("a basin, a plateau %.0f m up, a valley between",
                land.relief().high() / 100));
    }

    /** As the other, saying of the land {@code what} it is. */
    public LandPlace(final Card card, final Laid laid, final Stacked land, final Optional<Engines> walking,
                     final String what) {
        this.walking = walking;
        this.land = land;
        this.card = card;
        this.laid = laid;
        this.what = what;
        try {
            looks = new Looks(card, laid);
            meshed = new Meshed(looks, new Surfaced());
            // the largest blocks that fit the land a whole number of times each way, and all they open into
            int times = 1;
            while (whole(land.stack().across(), 2 * times) && whole(land.stack().along(), 2 * times)) {
                times *= 2;
            }
            roots.addAll(blocks(times).values());
            roots.forEach(this::make);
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

    /**
     * Puts a block on the card, if it is not there: the faces of all its layers together, in the frame of its
     * lowest, a sheet to each kind of ground, so it is a draw to each and no more.
     */
    private void make(final Block block) {
        if (block.ready()) {
            return;
        }
        final Stack stack = land.blocks(block.times());
        final Spot base = stack.corner(block.layers().getFirst());
        final Map<Cover, List<Patch>> covered = new LinkedHashMap<>();
        for (final TileAt at : block.layers()) {
            final Spot raised = new Spot(0, stack.corner(at).up() - base.up(), 0);
            for (final Sheet sheet : land.faces(at, block.times()).sheets()) {
                final List<Patch> all = covered.computeIfAbsent(sheet.cover(), cover -> new ArrayList<>());
                sheet.patches().forEach(patch -> all.add(new Patch(patch.corners().stream().map(corner ->
                        corner.plus(raised)).toList(), patch.facings())));
            }
        }
        final List<Whole.Piece> pieces = meshed.pieces(new Faces(List.of(), covered.entrySet().stream().map(one ->
                new Sheet(one.getValue(), one.getKey())).toList()));
        block.made(pieces.isEmpty() ? Optional.empty() : Optional.of(new Whole(card, laid, pieces)), card.copies(laid,
                1).filled(List.of(new Filling(laid.copy()).with("copied", new Mat4(new Vec3(base.across(), base.up(),
                        base.along())).columns()))));
        made++;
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
                + " triangles; %d blocks put on the card so far: %s", land.relief().side() / 100_000,
                land.relief().deep() / 100_000, land.tiles().size(), land.relief().tile() / 100, blocks, draws,
                triangles, made, what);
    }

    @Override
    public List<Dial> dials() {
        return walking.isPresent() ? List.of(figure) : List.of();
    }

    @Override
    public void readied(final Camera camera) {
        walking.ifPresent(engines -> engines.chosen(figure.step()));
        shown.clear();
        final List<Block> wanted = new ArrayList<>();
        roots.forEach(root -> looked(root, camera.eye(), wanted));
        settled = wanted.isEmpty();
        // the nearest first, a few a picture
        wanted.sort(Comparator.comparingDouble(Block::away));
        wanted.stream().limit(A_PICTURE).forEach(this::make);
    }

    /** Settles whether a block is drawn itself or as what it opens into, and what is wanted on the card for that. */
    private void looked(final Block block, final Vec3 eye, final List<Block> wanted) {
        block.seenFrom(eye.x(), eye.z());
        final boolean open = !block.children().isEmpty() && block.away() < Math.max(WIDTHS * block.size(), NEAR);
        if (open && block.children().stream().allMatch(Block::ready)) {
            block.children().forEach(child -> looked(child, eye, wanted));
        } else {
            shown.add(block);
            if (open) {
                for (final Block child : block.children()) {
                    if (!child.ready()) {
                        child.seenFrom(eye.x(), eye.z());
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

    private void closed(final Block block) {
        block.whole().ifPresent(Whole::close);
        block.copies().ifPresent(Copies::close);
        block.children().forEach(this::closed);
    }

    @Override
    public void close() {
        roots.forEach(this::closed);
        roots.clear();
        shown.clear();
        if (looks != null) {
            looks.close();
            looks = null;
        }
    }
}
