package melons.innocent.grounds.walk;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.aspects.Fit;
import melons.innocent.core.aspects.Needs;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Massed;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Stack;
import melons.innocent.grounds.core.Tile;
import melons.innocent.grounds.core.TileAt;
import melons.innocent.grounds.core.growing.GroundBlocks;
import melons.innocent.grounds.core.growing.Grounds;
import melons.innocent.grounds.core.growing.Grows;
import melons.innocent.physics.existences.Askers;
import melons.innocent.physics.existences.Aspects;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Natural land stacked in tiles, as one thing of the scene. A tile is known by where it is in the stack and nothing
 * more: its box follows from that with no work, and anything else of it (its shape, its faces) is worked out only
 * when it is asked, a tile at a time. A tile nobody reaches into is never made. What has been worked out of a tile's
 * shape is kept; it could be forgotten at any time and would come out the same.
 */
public final class Stacked {

    /** The land's name in the scene. */
    public static final String LAND = "the land";
    /** What its terrain's trees are called in a scene, where it has any. */
    public static final String TREES = "the trees";
    /** What the trees on a groundwork's ground are called, after its own name. */
    private static final String ITS_TREES = ", its trees";
    /** How far beside its foot any of a tree is met at the most, in centimetres. */
    private static final double BESIDE = 150;

    private final Relief relief;
    private final GroundBlocks ground;
    private final Tile tile = new Tile();
    private final Stack stack;
    private final Plan plan;
    private final List<TileAt> tiles;
    private final Map<TileAt, Umbrella> shapes = new ConcurrentHashMap<>();
    private final AtomicReference<Optional<FineLand>> fine = new AtomicReference<>(Optional.empty());

    public Stacked() {
        this(new Relief());
    }

    public Stacked(final Relief relief) {
        this(relief, new Grounds());
    }

    /** A land some of whose ground is groundworks': whose, is as {@code grounds} says. */
    public Stacked(final Relief relief, final Grounds grounds) {
        this(relief, grounds, List.copyOf(new Stack(relief).tiles()));
    }

    private Stacked(final Relief relief, final Grounds grounds, final List<TileAt> tiles) {
        this.relief = relief;
        this.ground = new GroundBlocks(relief, grounds);
        this.stack = new Stack(relief);
        this.plan = new Plan(tile.all());
        this.tiles = tiles;
    }

    /**
     * The same land, its heights {@code other}, which have it the same shape and may cover it otherwise: its tiles are
     * where they were, so nothing is looked for again.
     */
    public Stacked having(final Heights other) {
        return new Stacked(relief.having(other), ground.grounds(), tiles);
    }

    /** The blocks of its ground, terrain and groundworks, each of which answers for what grows on its own. */
    public GroundBlocks ground() {
        return ground;
    }

    /**
     * Its trees as things of a scene by their names, their trunks made as they are met: those of its terrain, and
     * those of each groundwork that has any, beside it as its barriers are, since whoever is borne by a groundwork is
     * stopped by what grows on its ground. None, where the land knows none to grow.
     */
    public Map<String, Umbrella> trees() {
        if (relief.heights().filter(heights -> heights.grows() || heights.woods().isPresent()).isEmpty()) {
            return Map.of();
        }
        final Bounds all = umbrella().bounds();
        final Map<String, Umbrella> trees = new ConcurrentSkipListMap<>(Map.of(TREES, new TreesInScene(ground
                .terrain(), all)));
        ground.grounds().rounds().entrySet().parallelStream().forEach(work -> {
            final Bounds round = work.getValue();
            final Grows grows = ground.work(work.getKey());
            final Spot size = round.most().minus(round.least());
            final Spot middle = round.middle();
            if (!grows.standing(middle.across(), middle.along(), Math.max(size.across(), size.along()) / 2).isEmpty()) {
                trees.put(work.getKey() + ITS_TREES, new TreesInScene(grows, new Bounds(new Spot(round.least().across()
                        - BESIDE, all.least().up(), round.least().along() - BESIDE), new Spot(round.most().across()
                                + BESIDE, all.most().up(), round.most().along() + BESIDE))));
            }
        });
        return trees;
    }

    public Relief relief() {
        return relief;
    }

    public Stack stack() {
        return stack;
    }

    /** Where every tile of it is; nothing of any is worked out for this. */
    public List<TileAt> tiles() {
        return tiles;
    }

    /** A tile's box in the land's frame, from where it is alone. */
    public Bounds box(final TileAt at) {
        final Spot corner = stack.corner(at);
        return new Bounds(corner, corner.plus(new Spot(relief.tile(), relief.tile(), relief.tile())));
    }

    private <V extends ValueObject> V asked(final TileAt at, final Attribute what, final Class<V> as) {
        return asked(relief, at, what, as);
    }

    private <V extends ValueObject> V asked(final Relief of, final TileAt at, final Attribute what,
                                            final Class<V> as) {
        final Existence one = tile.existence(at.toString(), Map.of(tile.relief(), of, tile.at(), at));
        final Ask ask = new Ask(one.id(), what);
        final Resolved answer = new Resolver(plan, wanted -> Map.of(one.id(), one)).resolved(List.of(ask));
        if (!answer.problems().isEmpty()) {
            throw new IllegalStateException(String.join("; ", answer.problems()));
        }
        return answer.value(ask, as).orElseThrow();
    }

    /** A tile's faces, in its own frame: worked out now, and kept by whoever asked. */
    public Faces faces(final TileAt at) {
        return asked(at, tile.offers().aspects().get(new Aspects.SurfaceLayout()), Faces.class);
    }

    /**
     * The land in blocks {@code times} as large as its tiles: where each is, as a stack of that size has them.
     * Nothing of any is worked out for this.
     */
    public Stack blocks(final int times) {
        return new Stack(relief.blocks(times));
    }

    /**
     * The faces of one of the land's blocks {@code times} as large as its tiles, in the block's own frame: the same
     * land had more coarsely, for the picture of what is far off. What is met is always the tiles as they are.
     */
    public Faces faces(final TileAt at, final int times) {
        return times == 1 ? faces(at) : asked(relief.blocks(times), at, tile.offers().aspects().get(
                new Aspects.SurfaceLayout()), Faces.class);
    }

    /** A tile's shape as it is met, in its own frame: worked out the first time it is asked. */
    public Umbrella shape(final TileAt at) {
        return shapes.computeIfAbsent(at, where -> {
            final List<Umbrella> solids = asked(where, tile.offers().aspects().get(new Aspects.SolidShape()),
                    Massed.class).solids();
            final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
            for (int solid = 0; solid < solids.size(); solid++) {
                parts.put("solid " + (solid + 1), new Umbrella.Fitted(new Frame(), solids.get(solid)));
            }
            return new Made(parts);
        });
    }

    /**
     * The faces of one of the land's tiles made finer, {@code finer} being the land had so many halvings finer (as
     * {@link Relief#finer} has it), in the tile's own frame: for the picture of what is near the eye.
     */
    public Faces faces(final TileAt at, final Relief finer) {
        return asked(finer, at, tile.offers().aspects().get(new Aspects.SurfaceLayout()), Faces.class);
    }

    /** How many tiles' shapes have been worked out so far: of its own tiles, and of its finer ones all told. */
    public int shaped() {
        return shapes.size() + fine.get().map(FineLand::shaped).orElse(0);
    }

    /**
     * The land as one umbrella object, whose parts are its tiles: as they are, or, where the land is made finer than
     * its points, its finer tiles, worked out only while something is near them, one such object for the land.
     */
    public Umbrella umbrella() {
        if (relief.fine() == 0) {
            return new Land(this);
        }
        synchronized (fine) {
            if (fine.get().isEmpty()) {
                fine.set(Optional.of(new FineLand(this)));
            }
            return fine.get().orElseThrow();
        }
    }

    /** The land alone in a scene. No tile is worked out for it; the contracts are held to by the plan alone. */
    public Scene scene() {
        final Needs moves = new Needs(new Askers.SurfaceMoves(), Set.of(new Aspects.SolidShape()));
        final List<String> problems = new ArrayList<>(plan.problems());
        problems.addAll(new Fit(tile.contracts(), plan).problems(moves, tile.offers()));
        if (!problems.isEmpty()) {
            throw new IllegalStateException(String.join("; ", problems));
        }
        final Changes land = new Scene().changes().rooted(LAND, umbrella(), new Frame(new Spot(0, 0, 0)));
        // and its trees beside it, where the land knows any to grow
        Changes all = land;
        for (final Map.Entry<String, Umbrella> trees : trees().entrySet()) {
            all = all.rooted(trees.getKey(), trees.getValue(), new Frame(new Spot(0, 0, 0)));
        }
        return all.scene();
    }
}
