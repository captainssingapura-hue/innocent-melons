package melons.innocent.grounds.works;

import melons.innocent.core.aspects.Fit;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Blocks;
import melons.innocent.core.scene.Boxes;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Pad;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.towers.core.Bearings;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Buildings sited on a land: each standing level where it is said, with whatever groundwork it is given between it
 * and the land. The land is cut to each groundwork's pad, the groundwork is attached to the land, and the building to
 * its groundwork; a building given none is set on the land as it is, a block stacked blindly. Neither the building nor
 * the land is told of the other.
 */
public final class Sited {

    /** How far apart the land is looked at under a building, to find the level its foot is put at. */
    private static final double LOOKED = 250;

    private final Tower tower;
    private final Relief natural;
    private final List<Asked> asked;
    private final Groundwork work;
    private final Stand towers;
    private final List<Plot> plots;
    private final Relief relief;
    private final Stacked land;
    private final Resolved resolved;

    /** What is asked for a building to be sited: the building, where its middle is, and its groundwork if any. */
    public record Asked(Existence building, String said, double across, double along, Optional<Filled> filled) {
    }

    /**
     * One building's plot.
     *
     * @param stood  the building
     * @param site   where it stands
     * @param filled what its groundwork is filled with, or nothing for no groundwork
     */
    public record Plot(Matrix.Stood stood, Site site, Optional<Filled> filled) {

        /** The building's name. */
        public String name() {
            return stood.existence().id().address();
        }

        /** Its groundwork's name. */
        public String work() {
            return name() + ": its groundwork";
        }
    }

    public Sited(final Relief natural, final Tower tower, final List<Asked> asked) {
        this.tower = tower;
        this.natural = natural;
        this.asked = List.copyOf(asked);
        this.work = new Groundwork(tower);
        this.towers = new Stand(tower, new Matrix(tower, asked.stream().map(one -> new Matrix.Stood(one.building(),
                "sited", one.said(), one.across(), one.along())).toList()));
        final List<Plot> found = new ArrayList<>();
        Relief cut = natural;
        for (int which = 0; which < asked.size(); which++) {
            final Matrix.Stood stood = towers.matrix().stood().get(which);
            final Skeleton frame = towers.skeleton(stood);
            final Site site = new Site(stood.across(), stood.along(), level(natural, stood, frame));
            found.add(new Plot(stood, site, asked.get(which).filled()));
            if (asked.get(which).filled().isPresent()) {
                final double apron = asked.get(which).filled().get().apron();
                cut = cut.with(new Pad(site.across(), site.along(), frame.wide() + apron, frame.deep() + apron,
                        site.foot()));
            }
        }
        this.plots = List.copyOf(found);
        this.relief = cut;
        this.land = new Stacked(cut);
        this.resolved = worked();
    }

    private Sited(final Sited other, final Filled filled) {
        this.tower = other.tower;
        this.natural = other.natural;
        this.asked = other.asked;
        this.work = other.work;
        this.towers = other.towers;
        this.plots = other.plots.stream().map(plot -> new Plot(plot.stood(), plot.site(), plot.filled().map(
                was -> filled))).toList();
        this.relief = other.relief;
        this.land = other.land;
        this.resolved = worked();
    }

    /** The same buildings on the same land, every groundwork there is filled otherwise. */
    public Sited filled(final Filled filled) {
        // an earthwork reaches beyond its building, so the land is cut for it afresh
        return filled.apron() > 0 ? new Sited(natural, tower, asked.stream().map(one -> new Asked(one.building(),
                one.said(), one.across(), one.along(), one.filled().map(was -> filled))).toList())
                : new Sited(this, filled);
    }

    /** The level a building's foot is put at: the mean of the land as it lies under it. */
    private double level(final Relief natural, final Matrix.Stood stood, final Skeleton frame) {
        double sum = 0;
        int count = 0;
        for (double x = -frame.wide(); x <= frame.wide(); x += LOOKED) {
            for (double z = -frame.deep(); z <= frame.deep(); z += LOOKED) {
                sum += natural.natural(stood.across() + x, stood.along() + z);
                count++;
            }
        }
        return Math.rint(sum / count);
    }

    private Id id(final Plot plot) {
        return new Id(work.kind(), plot.work());
    }

    private Resolved worked() {
        final Map<Attribute, Slot> slots = new HashMap<>(tower.all());
        slots.putAll(work.slots());
        final Plan plan = new Plan(slots);
        final Map<Id, Existence> works = new HashMap<>();
        final List<Ask> asks = new ArrayList<>();
        for (final Plot plot : plots) {
            asks.add(new Ask(plot.stood().existence().id(), tower.bears()));
            if (plot.filled().isPresent()) {
                final Existence one = work.existence(plot.work(), Map.of(work.of(), plot.stood().existence().id(),
                        work.site(), plot.site(), work.land(), relief, work.filled(), plot.filled().get()));
                works.put(one.id(), one);
                List.of(work.anchors(), work.boxes(), work.solid(), work.faces()).forEach(asked -> asks.add(
                        new Ask(one.id(), asked)));
            }
        }
        final Resolved answers = new Resolver(plan, wanted -> {
            final Map<Id, Existence> all = new HashMap<>(towers.matrix().existences().found(wanted));
            wanted.stream().filter(works::containsKey).forEach(id -> all.put(id, works.get(id)));
            return all;
        }).resolved(asks);
        final List<String> problems = new ArrayList<>(answers.problems());
        problems.addAll(new Fit(work.contracts(), plan).problems(towers.moves(), work.offers()));
        if (!problems.isEmpty()) {
            throw new IllegalStateException(String.join("; ", problems));
        }
        return answers;
    }

    public List<Plot> plots() {
        return plots;
    }

    /** The land, cut for each groundwork. */
    public Relief relief() {
        return relief;
    }

    public Stacked land() {
        return land;
    }

    public Stand towers() {
        return towers;
    }

    /** Where a plot's building bears, in the building's own frame. */
    public Bearings bears(final Plot plot) {
        return resolved.value(new Ask(plot.stood().existence().id(), tower.bears()), Bearings.class).orElseThrow();
    }

    /** A plot's groundwork worked out; asked only of a plot that has one. */
    public Anchors anchors(final Plot plot) {
        return resolved.value(new Ask(id(plot), work.anchors()), Anchors.class).orElseThrow();
    }

    /** A plot's groundwork in the box model: its block. */
    public Bounds block(final Plot plot) {
        return resolved.value(new Ask(id(plot), work.boxes()), Boxes.class).orElseThrow().round();
    }

    /** A plot's groundwork as it is drawn. */
    public Faces faces(final Plot plot) {
        return resolved.value(new Ask(id(plot), work.faces()), Faces.class).orElseThrow();
    }

    /** A plot's groundwork as it is met, in the building's frame. */
    public List<Bounds> solid(final Plot plot) {
        return resolved.value(new Ask(id(plot), work.solid()), Blocks.class).orElseThrow().all();
    }

    private Umbrella umbrella(final Plot plot) {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        final List<Bounds> solids = solid(plot);
        for (int solid = 0; solid < solids.size(); solid++) {
            parts.put("anchor " + (solid + 1), new Umbrella.Fitted(new Frame(), new Plain(solids.get(solid))));
        }
        return new Made(parts);
    }

    /** The land, each groundwork attached to it, and each building attached to its groundwork or set on the land. */
    public Scene scene() {
        return scene(true);
    }

    /**
     * As the other where {@code works}; else the land as it is cut and each building set on it with no groundwork in
     * the scene at all, as it is when the groundwork is not shown.
     */
    public Scene scene(final boolean works) {
        towers.fits(towers.moves());
        Changes changes = land.scene().changes();
        for (final Plot plot : plots) {
            final Frame at = new Frame(new Spot(plot.site().across(), plot.site().foot(), plot.site().along()));
            final Umbrella building = towers.umbrella(plot.stood());
            if (works && plot.filled().isPresent()) {
                changes = changes.set(plot.work(), umbrella(plot), new Path(Stacked.LAND), at)
                        .set(plot.name(), building, new Path(plot.work()), new Frame());
            } else {
                changes = changes.set(plot.name(), building, new Path(Stacked.LAND), at);
            }
        }
        return changes.scene();
    }
}
