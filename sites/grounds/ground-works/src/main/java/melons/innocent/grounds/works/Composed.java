package melons.innocent.grounds.works;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Massed;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.grounds.walk.HousesInScene;
import melons.innocent.grounds.walk.Stacked;

import java.util.ArrayList;
import java.util.HashSet;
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
        this(new Sited(base.natural(), base.kinds(), base.composed(), base.lettings(), base.furniture(),
                stretches.stream().flatMap(one -> one.dug().stream()).toList()), stretches);
    }

    /**
     * All of it as one scene: each groundwork, and each thing laid on one, at the top level where it stands in the
     * world, as a building and its groundwork are.
     */
    public Scene scene() {
        Changes changes = sited.scene().changes();
        for (final Stretch one : stretches) {
            final Spot at = one.banked().at();
            changes = changes.rooted(one.name(), umbrella(one.banked().solid()), new Frame(at));
            for (final Stretch.Laid laid : one.laid()) {
                changes = changes.rooted(laid.name(), umbrella(laid.body().solid()), new Frame(laid.body().at()));
            }
        }
        if (!houses.isEmpty()) {
            changes = changes.rooted(HousesInScene.NAME, new HousesInScene(houses), new Frame(new Spot(0, 0, 0)));
        }
        return changes.scene();
    }

    /**
     * The names of what a machine on its roads is borne by, and so never runs into: the land, and all that is laid along
     * it, within whose edges its own engine keeps it.
     */
    public Set<String> bears() {
        final Set<String> names = new HashSet<>(Set.of(Stacked.LAND));
        stretches.forEach(one -> {
            names.add(one.name());
            one.laid().forEach(on -> names.add(on.name()));
        });
        return Set.copyOf(names);
    }

    private Umbrella umbrella(final Massed solid) {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        final List<Umbrella.Fitted> lengths = solid.lengths();
        for (int part = 0; part < lengths.size(); part++) {
            parts.put("length " + (part + 1), lengths.get(part));
        }
        return new Made(parts);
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
