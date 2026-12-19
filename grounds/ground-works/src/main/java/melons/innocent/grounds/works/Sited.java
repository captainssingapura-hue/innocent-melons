package melons.innocent.grounds.works;

import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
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
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.tenancies.lettings.Tenants;
import melons.innocent.towers.core.Bearings;
import melons.innocent.towers.core.Generic;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.TreeMap;

/**
 * Buildings sited on a land, of whatever kinds: each standing level where it is said, with whatever groundwork it is
 * given between it and the land. Each groundwork says itself what it cuts out of the land, which is only passed on
 * here; it is attached to the land, and the building to it. A building given none is set on the land as it is, a block
 * stacked blindly. Neither the building nor the land is told of the other, and the buildings of each kind are worked
 * out apart.
 */
public final class Sited {

    /** How far apart the land is looked at under a building, to find the level its foot is put at. */
    private static final double LOOKED = 250;

    private final List<Generic> kinds;
    private final Relief natural;
    private final List<Asked> asked;
    private final Map<Kind, Stand> stands;
    private final List<Plot> plots;
    private final Relief relief;
    private final Stacked land;
    private final Map<Kind, Kinded> worked;
    private final Lettings lettings;
    private final Optional<Tenants> tenants;
    private final Furniture furniture;
    private final Optional<Stand> furnished;

    /**
     * What is asked for a building to be sited: the building, where its middle is, its groundwork if any, and the
     * level its foot is to stand at, if one is said; where none is, its foot is put at the mean of the land under it.
     */
    public record Asked(Existence building, String said, double across, double along, Optional<Filled> filled,
                        OptionalDouble level) {

        /** Its foot at the mean of the land under it. */
        public Asked(final Existence building, final String said, final double across, final double along,
                     final Optional<Filled> filled) {
            this(building, said, across, along, filled, OptionalDouble.empty());
        }

        /** The same, its groundwork filled as {@code with} where it has one. */
        Asked filled(final Filled with) {
            return new Asked(building, said, across, along, filled.map(was -> with), level);
        }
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

        /** The kind of building it is. */
        Kind kind() {
            return stood.existence().id().kind();
        }
    }

    /** Towers alone. */
    public Sited(final Relief natural, final Tower tower, final List<Asked> asked) {
        this(natural, List.<Generic>of(tower), asked);
    }

    /** Buildings each of one of {@code kinds}, which every one asked must be, with nothing let in them. */
    public Sited(final Relief natural, final List<Generic> kinds, final List<Asked> asked) {
        this(natural, kinds, asked, new Lettings());
    }

    /**
     * Buildings each of one of {@code kinds}, which every one asked must be; and in the rows of shop houses among them
     * whatever {@code lettings} lets, each row told which of its floors to leave out for it, every tenancy set in its
     * row in the scene.
     */
    public Sited(final Relief natural, final List<Generic> kinds, final List<Asked> asked, final Lettings lettings) {
        this(natural, kinds, asked, lettings, new Furniture());
    }

    /**
     * As the other, and {@code furniture} besides: what stands on the land and is no building, each set on the land
     * where it is said to stand.
     */
    public Sited(final Relief natural, final List<Generic> kinds, final List<Asked> asked, final Lettings lettings,
                 final Furniture furniture) {
        this.furniture = furniture;
        this.furnished = furniture.stand();
        this.kinds = List.copyOf(kinds);
        this.natural = natural;
        this.lettings = lettings;
        this.asked = new Letted(this.kinds, lettings).opened(List.copyOf(asked));
        this.tenants = new Letted(this.kinds, lettings).tenants(asked);
        this.stands = stands(this.kinds, this.asked);
        final List<Plot> found = new ArrayList<>();
        for (final Asked one : this.asked) {
            final Stand stand = stands.get(one.building().id().kind());
            final Matrix.Stood stood = stand.matrix().stood().stream().filter(it -> it.existence().equals(
                    one.building())).findFirst().orElseThrow();
            final Skeleton frame = stand.skeleton(stood);
            final Site site = new Site(stood.across(), stood.along(), one.level().orElseGet(() -> level(natural,
                    stood, frame)));
            found.add(new Plot(stood, site, one.filled()));
        }
        this.plots = List.copyOf(found);
        this.worked = worked();
        this.relief = cut();
        this.land = new Stacked(relief);
    }

    private Sited(final Sited other, final Filled filled) {
        this.kinds = other.kinds;
        this.natural = other.natural;
        this.asked = other.asked;
        this.lettings = other.lettings;
        this.tenants = other.tenants;
        this.furniture = other.furniture;
        this.furnished = other.furnished;
        this.stands = other.stands;
        this.plots = other.plots.stream().map(plot -> new Plot(plot.stood(), plot.site(), plot.filled().map(
                was -> filled))).toList();
        this.worked = worked();
        this.relief = cut();
        this.land = relief.equals(other.relief) ? other.land : new Stacked(relief);
    }

    /** The land with whatever the groundworks cut out of it, each what it says itself. */
    private Relief cut() {
        return natural.with(plots.stream().filter(plot -> plot.filled().isPresent()).map(this::cut).toList());
    }

    /** A stand for each kind there is a building of, in the order the kinds are said. */
    private Map<Kind, Stand> stands(final List<Generic> all, final List<Asked> asked) {
        final Map<Kind, Stand> made = new LinkedHashMap<>();
        for (final Generic kind : all) {
            final List<Matrix.Stood> stood = asked.stream().filter(one -> one.building().id().kind().equals(
                    kind.kind())).map(one -> new Matrix.Stood(one.building(), "sited", one.said(), one.across(),
                    one.along())).toList();
            if (!stood.isEmpty()) {
                // a matrix keeps a tower for rows of its own, which these are not
                made.put(kind.kind(), new Stand(kind, new Matrix(kind instanceof Tower tower ? tower : new Tower(),
                        stood)));
            }
        }
        asked.stream().filter(one -> !made.containsKey(one.building().id().kind())).findFirst().ifPresent(one -> {
            throw new IllegalArgumentException(one.building().id() + " is of no kind said to be sited");
        });
        return made;
    }

    private Map<Kind, Kinded> worked() {
        final Map<Kind, Kinded> all = new LinkedHashMap<>();
        for (final Generic kind : kinds) {
            final Stand stand = stands.get(kind.kind());
            if (stand != null) {
                all.put(kind.kind(), new Kinded(kind, stand, plots.stream().filter(plot -> plot.kind().equals(
                        kind.kind())).toList(), natural));
            }
        }
        return all;
    }

    /** The same buildings on the same land, every groundwork there is filled otherwise. */
    public Sited filled(final Filled filled) {
        // an earthwork reaches beyond its building, and how it is filled is then asked of each afresh
        return filled.apron() > 0 ? new Sited(natural, kinds, asked.stream().map(one -> one.filled(filled)).toList(),
                lettings, furniture)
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

    private Kinded kinded(final Plot plot) {
        return worked.get(plot.kind());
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

    /** The buildings of each kind as they stand, a stand to each kind there is one of, and what is let in them. */
    public List<Stand> stands() {
        final List<Stand> all = new ArrayList<>(stands.values());
        tenants.ifPresent(let -> all.add(let.stand()));
        furnished.ifPresent(all::add);
        return List.copyOf(all);
    }

    /** What is let in them, as it is worked out; nothing, where nothing is let. */
    public Optional<Tenants> tenants() {
        return tenants;
    }

    /** The skeleton of a plot's building: its lines and levels, in its own frame. */
    public Skeleton skeleton(final Plot plot) {
        return stands.get(plot.kind()).skeleton(plot.stood());
    }

    /** Where a plot's building bears, in the building's own frame. */
    public Bearings bears(final Plot plot) {
        return kinded(plot).bears(plot);
    }

    /** A plot's groundwork worked out; asked only of a plot that has one. */
    public Anchors anchors(final Plot plot) {
        return kinded(plot).anchors(plot);
    }

    /** What a plot's groundwork cuts out of the land. */
    public Pad cut(final Plot plot) {
        return kinded(plot).cut(plot);
    }

    /** A plot's groundwork as whoever asks about a spot has it, in the land's frame. */
    public Work work(final Plot plot) {
        final Spot at = new Spot(plot.site().across(), plot.site().foot(), plot.site().along());
        return new Work(plot.work(), cut(plot), solid(plot).stream().map(box -> new Bounds(box.least().plus(at), box
                .most().plus(at))).toList());
    }

    /** What there is at any spot, of the land and of the groundworks in it, those asked first. */
    public Earthly earthly() {
        return new Earthly(natural, plots.stream().filter(plot -> plot.filled().isPresent()).map(this::work).toList());
    }

    /** A plot's groundwork in the box model: its block. */
    public Bounds block(final Plot plot) {
        return kinded(plot).block(plot);
    }

    /** A plot's groundwork as it is drawn. */
    public Faces faces(final Plot plot) {
        return kinded(plot).faces(plot);
    }

    /** A plot's groundwork as it is met, in the building's frame. */
    public List<Bounds> solid(final Plot plot) {
        return kinded(plot).solid(plot);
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
        stands().forEach(stand -> stand.fits(stand.moves()));
        Changes changes = land.scene().changes();
        for (final Plot plot : plots) {
            final Frame at = new Frame(new Spot(plot.site().across(), plot.site().foot(), plot.site().along()));
            final Umbrella building = stands.get(plot.kind()).umbrella(plot.stood());
            if (works && plot.filled().isPresent()) {
                changes = changes.set(plot.work(), umbrella(plot), new Path(Stacked.LAND), at)
                        .set(plot.name(), building, new Path(plot.work()), new Frame());
            } else {
                changes = changes.set(plot.name(), building, new Path(Stacked.LAND), at);
            }
        }
        final Changes made = changes;
        final Changes let = tenants.map(them -> them.into(made)).orElse(made);
        return furnished.map(stand -> furniture.into(let, stand)).orElse(let).scene();
    }
}
