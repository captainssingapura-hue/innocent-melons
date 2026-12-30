package melons.innocent.grounds.works;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Covers;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Clad;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.grounds.core.growing.GroundBlocks;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.grounds.walk.HousesInScene;
import melons.innocent.grounds.walk.Stacked;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

/**
 * All that a base comes to: its land, dug for whatever is on it, the buildings sited on that, and whatever is laid
 * along it.
 *
 * @param sited     the buildings on the land
 * @param stretches what is laid along it
 * @param houses    the stand-in houses on it, where its heights say there are any: none where a road is laid
 */
public record Composed(Sited sited, List<Stretch> stretches, List<Housed> houses) {

    /** How near the land's top a spot is to be on it, in centimetres. */
    private static final double ON = 5;
    /** What the barriers along a thing are called, after its own name. */
    private static final String BARRIERS = ", its barriers";
    /** How far from its faces anything is met at the most; and a barrier, whose slopes are drawn and met as steps. */
    private static final double DRAWN = 5;
    private static final double STEPPED = 15;

    public Composed {
        stretches = List.copyOf(stretches);
        houses = List.copyOf(houses);
    }

    /** With the stand-in houses its land knows of, but for those a road is laid through. */
    public Composed(final Sited sited, final List<Stretch> stretches) {
        this(sited, stretches, new OffTheRoads(stretches).of(sited.relief()));
    }

    /** Buildings alone. */
    public Composed(final Sited sited) {
        this(sited, List.of());
    }

    public Composed(final Base base) {
        // none of them knows of another, so each can be worked out at the same time as the others
        this(base, base.laid().parallelStream().map(one -> one.on(base.natural())).toList());
    }

    private Composed(final Base base, final List<Stretch> stretches) {
        this(stretches, new Sited(base.natural(), base.kinds(), base.composed(), base.lettings(), base.furniture(),
                stretches.stream().flatMap(one -> one.dug().stream()).toList()));
    }

    /** Each seen as it is on the land as all of them leave it. */
    private Composed(final List<Stretch> stretches, final Sited sited) {
        this(sited, new Bared(sited.relief(), stretches).all());
    }

    /**
     * All of it as one scene: each groundwork, and each thing laid on one, at the top level where it stands in the
     * world, as a building and its groundwork are; and the barriers along a thing beside it, a thing of their own,
     * which bars where the other bears.
     */
    public Scene scene() {
        final Scene ground = sited.scene();
        final Umbrella land = ground.umbrella(new Path(Stacked.LAND));
        Changes changes = ground.changes();
        for (final Stretch one : stretches) {
            final Spot at = one.banked().at();
            changes = changes.rooted(one.name(), umbrella(one.banked(), one.banked().solid().lengths(), land, DRAWN),
                    new Frame(at));
            for (final Stretch.Laid laid : one.laid()) {
                final Stretch.Body body = laid.body();
                changes = changes.rooted(laid.name(), umbrella(body, body.solid().lengths(), land, DRAWN),
                        new Frame(body.at()));
                if (!body.solid().barring().isEmpty()) {
                    changes = changes.rooted(laid.name() + BARRIERS, umbrella(body, body.solid().barring(), land,
                            STEPPED), new Frame(body.at()));
                }
            }
        }
        if (!houses.isEmpty()) {
            changes = changes.rooted(HousesInScene.NAME, new HousesInScene(houses), new Frame(new Spot(0, 0, 0)));
        }
        return changes.scene();
    }

    /**
     * The names of what a machine on its roads is borne by, and so never runs into: the land, and all that is laid
     * along it, within whose edges its own engine keeps it.
     */
    public Set<String> bears() {
        final Set<String> names = new HashSet<>(Set.of(Stacked.LAND));
        stretches.forEach(one -> {
            names.add(one.name());
            one.laid().forEach(on -> names.add(on.name()));
        });
        return Set.copyOf(names);
    }

    /**
     * What of its solid is in {@code lengths}, length by length, saying of itself at any spot what it is drawn with
     * there. Of a groundwork only what is over the land is drawn: where its top is the land's, as in a cutting, what is
     * seen is the land, and it says so. Where neither is, it is of what all of it is covered with, if that is one
     * thing.
     */
    private Umbrella umbrella(final Stretch.Body body, final List<Umbrella.Fitted> lengths, final Umbrella land,
                              final double near) {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        for (int part = 0; part < lengths.size(); part++) {
            parts.put("length " + (part + 1), lengths.get(part));
        }
        final Covers covers = new Covers(body.faces());
        final Set<Node> all = new HashSet<>();
        body.faces().sheets().forEach(sheet -> all.add(sheet.cover().material()));
        body.faces().panels().forEach(panel -> all.add(panel.cover().material()));
        final Optional<Node> only = all.size() == 1 ? all.stream().findFirst() : Optional.empty();
        return new Clad(new Made(parts), spot -> covers.at(spot, near).map(Cover::material).or(() -> Optional.of(
                spot.plus(body.at())).filter(at -> Math.abs(sited.relief().high(at.across(), at.along()) - at.up()) < ON)
                .flatMap(land::madeOf)).or(() -> only));
    }

    /**
     * The blocks of its ground, terrain and groundworks, each of which answers for what grows on what is its own. Asked
     * of the land as nature left it: whatever is dug or banked up in that is a groundwork's.
     */
    public GroundBlocks blocks() {
        final Map<String, Claim> claims = new LinkedHashMap<>();
        sited.plots().stream().filter(plot -> plot.filled().isPresent()).forEach(plot -> claims.put(plot.work(), sited
                .takes(plot)));
        stretches.forEach(one -> claims.put(one.name(), one.takes()));
        return new GroundBlocks(sited.natural(), claims);
    }

    /** What there is at any spot, of the land and of the groundworks in it, those asked first. */
    public Earthly earthly() {
        final List<Work> works = new ArrayList<>(sited.works());
        stretches.forEach(one -> works.addAll(works(one)));
        return new Earthly(sited.natural(), works);
    }

    /** A stretch's groundwork as whoever asks about a spot has it, in the land's frame: length by length. */
    public List<Work> works(final Stretch one) {
        final Spot at = one.banked().at();
        final List<Umbrella> solids = one.banked().solid().solids();
        final List<Work> works = new ArrayList<>();
        for (int k = 0; k < solids.size(); k++) {
            final Umbrella solid = solids.get(k);
            works.add(new Work(one.name(), k < one.dug().size() ? Optional.of(one.dug().get(k)) : Optional
                    .empty(), List.of(new Plain(new Bounds(solid.bounds().least().plus(
                    at), solid.bounds().most().plus(at)), spot -> solid.form().orElseThrow().off(spot.minus(at))))));
        }
        return works;
    }
}
