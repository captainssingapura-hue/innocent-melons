package melons.innocent.grounds.walk;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Future;
import java.util.function.Predicate;

/**
 * Stacked land on the card, as a tree of blocks, as a building is one block from far off and opens into its storeys
 * near to. The whole land is a few large blocks, each the land's own shape had coarsely; a block opens into the four
 * half its size where the eye is within a few of its widths, down to the tiles as they are. A block is drawn itself
 * until all four it opens into are on the card, so no hole opens; they are put there a few a picture, the nearest
 * first. Where the land is made finer than its points, a tile opens on into tiles halved each way near the eye, as
 * {@link Finer} says. Only the picture is so: what is met is always the finest tiles, wherever the eye is.
 */
public final class LandPlace implements Place {

    /** How far ahead of the eye blocks are made ready, seconds of its going. */
    private static final double AHEAD = 2.5;

    private OpenedBlocks opened;
    private final Optional<Engines> walking;
    private final Optional<Edge> edge;
    private PeakSigns peaks;
    private final Dial figure = new Dial("The figure", List.of("the bot", "the robot dog"),
            "dog".equals(System.getProperty("pitch.figure", "bot")) ? 1 : 0);
    private final Stacked land;
    private final Card card;
    private final Laid laid;
    private final String what;
    private Looks looks;
    private BlockMaker maker;
    private LowGrowth low;
    private final Finer finer;
    private final LandHides hides = new LandHides();
    private Optional<Motion> moving = Optional.empty();
    private boolean settled;
    private int toMake;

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
        this(card, laid, land, walking, what, edge, called, new Reach().nearer());
    }

    /** As the other, taken to be so many times nearer than it is: its blocks open as if it were ({@link Reach}). */
    public LandPlace(final Card card, final Laid laid, final Stacked land, final Optional<Engines> walking,
                     final String what, final Optional<Edge> edge, final Called called, final double nearer) {
        this.walking = walking;
        this.edge = edge;
        this.land = land;
        this.card = card;
        this.laid = laid;
        this.what = what;
        this.finer = new Finer(land.relief());
        try {
            looks = new Looks(card, laid);
            maker = new BlockMaker(card, laid, land, new Meshed(looks, new Surfaced()), finer.deep());
            low = new LowGrowth(card, laid);
            final List<Block> roots = new Blocks(land, nearer).largest();
            opened = new OpenedBlocks(roots, maker, finer);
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

    /**
     * Has the land drawn as {@code other} from now on, which is the same shape covered otherwise ({@link
     * Stacked#having}). Each block drawn is made again, the nearest first, and is as it was until then, so nothing is
     * missing meanwhile; one not drawn is made again when it next is. On the card's thread.
     */
    public void covered(final Stacked other) {
        maker.covered(other);
        settled = false;
    }

    /** Whether the land's woods are drawn with it, so that nobody else is to draw what grows. */
    public boolean wooded() {
        return maker.seen().tops().isPresent();
    }

    /** How many blocks the last view wanted made, or made again. */
    public int toMake() {
        return toMake;
    }

    /** Has only the tiles drawn whose names pass; every tile, unless said. Blocks larger than a tile always are. */
    public void only(final Predicate<String> passes) {
        opened.only(passes);
    }

    /** How many blocks have anything to draw, and how many of them are drawn now. */
    public String drawing() {
        return opened.drawing();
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
        return new Saying(land, List.copyOf(opened.shown()), maker.said(), maker.busy(), what).said();
    }

    @Override
    public List<Dial> dials() {
        final List<Dial> dials = new ArrayList<>(walking.isPresent() ? List.of(figure) : List.of());
        edge.ifPresent(one -> dials.add(one.dial()));
        dials.add(peaks.dial());
        dials.add(maker.far().dial());
        dials.addAll(finer.dials());
        if (wooded()) {
            dials.add(low.dial());
        }
        return dials;
    }

    /** Told how its observer moves, so blocks are ready where the eye is going before it is there. */
    @Override
    public void moving(final Motion observer) {
        this.moving = Optional.of(observer);
    }

    @Override
    public void readied(final Camera camera) {
        begun(camera);
        loaded(camera);
    }

    @Override
    public void begun(final Camera camera) {
        walking.ifPresent(engines -> engines.chosen(figure.step()));
        edge.ifPresent(Edge::told);
    }

    /** The land's blocks chosen and put on the card: no step changes the land, so the run steps on meanwhile. */
    @Override
    public void loaded(final Camera camera) {
        peaks.from(camera.eye());
        maker.tended(finer.deep());
        final Spot soon = moving.map(observer -> observer.ahead(AHEAD)).orElse(new Spot(camera.eye().x(),
                camera.eye().y(), camera.eye().z()));
        final List<Block> wanted = opened.seen(camera.eye(), soon);
        low.tended(camera.eye(), maker.seen());
        settled = wanted.isEmpty() && maker.busy() == 0 && !maker.far().busy() && low.settled();
        toMake = wanted.size();
        maker.wanted(wanted);
    }

    /** Whether every block is open as far as it is wanted: a film waits for it. */
    @Override
    public boolean settled() {
        return settled;
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        if (opened.shown().stream().allMatch(opened::passes)) {
            hides.told(pass, camera, opened.shown());
        }
        for (final Block block : opened.shown()) {
            if (opened.passes(block)) {
                block.whole().ifPresent(whole -> whole.drawn(pass, camera, block.copies().orElseThrow(), new Mat4(),
                        maker.far().worn()));
            }
        }
        maker.stands().drawn(pass, camera, opened.visited().stream().flatMap(block -> block.stand().stream())
                .toList());
        low.drawn(pass, camera);
    }

    /** The signs over its peaks: aids to whoever looks, laid over the finished picture and no part of the land. */
    @Override
    public void laidOver(final Pass pass, final Camera camera) {
        peaks.drawn(pass, camera);
    }

    @Override
    public void close() {
        hides.close();
        if (peaks != null) {
            peaks.close();
            peaks = null;
        }
        if (low != null) {
            low.close();
            low = null;
        }
        if (maker != null) {
            maker.close();
            maker = null;
        }
        if (opened != null) {
            opened.close();
            opened = null;
        }
        if (looks != null) {
            looks.close();
            looks = null;
        }
    }
}
