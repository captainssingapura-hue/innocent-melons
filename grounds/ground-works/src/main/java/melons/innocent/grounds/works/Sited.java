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
import melons.innocent.grounds.core.Dug;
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
import java.util.stream.Stream;

/**
 * Buildings sited on a land, of whatever kinds: each standing level where it is said, with whatever groundwork it is
 * given between it and the land. Each groundwork says itself what it cuts out of the land, which is only passed on
 * here; it is attached to the land, and the building to it. A building given none is set on the land as it is, a block
 * stacked blindly. Neither the building nor the land is told of the other, and the buildings of each kind are worked
 * out apart.
 */
public final class Sited {

    private final List<Generic> kinds;
    private final Relief natural;
    private final Map<Kind, Stand> stands;
    private final List<Plot> plots;
    private final Relief relief;
    private final Stacked land;
    private final Map<Kind, Kinded> worked;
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
        this(natural, kinds, asked, lettings, furniture, List.of());
    }

    /** As the other, on a land in which {@code besides} is dug for whatever else is on it. */
    Sited(final Relief natural, final List<Generic> kinds, final List<Asked> asked, final Lettings lettings,
          final Furniture furniture, final List<Dug> besides) {
        this.furniture = furniture;
        this.furnished = furniture.stand();
        this.kinds = List.copyOf(kinds);
        this.natural = natural;
        final List<Asked> opened = new Letted(this.kinds, lettings).opened(List.copyOf(asked));
        this.tenants = new Letted(this.kinds, lettings).tenants(asked);
        final Siting siting = new Siting(natural, this.kinds, opened);
        this.stands = siting.stands();
        this.plots = siting.plots(stands);
        this.worked = worked();
        // whatever each groundwork says itself that it cuts out, and what is dug besides
        this.relief = natural.with(Stream.concat(besides.stream(), works().stream().flatMap(one -> one.cut()
                .stream())).toList());
        this.land = new Stacked(relief);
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
        return new Work(plot.work(), cut(plot), solid(plot).stream().map(box -> new Plain(new Bounds(box.least().plus(
                at), box.most().plus(at)))).toList());
    }

    Relief natural() {
        return natural;
    }

    /** Every groundwork as whoever asks about a spot has it. */
    List<Work> works() {
        return plots.stream().filter(plot -> plot.filled().isPresent()).map(this::work).toList();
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
        stands().forEach(stand -> stand.fits(stand.moves()));
        Changes changes = land.scene().changes();
        for (final Plot plot : plots) {
            final Frame at = new Frame(new Spot(plot.site().across(), plot.site().foot(), plot.site().along()));
            final Umbrella building = stands.get(plot.kind()).umbrella(plot.stood());
            if (plot.filled().isPresent()) {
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
