package melons.innocent.grounds.works;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Massed;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.walk.Stacked;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * All that a base comes to: its land, dug for whatever is on it, the buildings sited on that, and whatever is laid
 * along it.
 *
 * @param sited     the buildings on the land
 * @param stretches what is laid along it
 */
public record Composed(Sited sited, List<Stretch> stretches) {

    public Composed {
        stretches = List.copyOf(stretches);
    }

    /** Buildings alone. */
    public Composed(final Sited sited) {
        this(sited, List.of());
    }

    public Composed(final Base base) {
        this(base, base.laid().stream().map(one -> one.on(base.natural())).toList());
    }

    private Composed(final Base base, final List<Stretch> stretches) {
        this(new Sited(base.natural(), base.kinds(), base.composed(), base.lettings(), base.furniture(),
                stretches.stream().map(Stretch::dug).toList()), stretches);
    }

    /** All of it as one scene: each groundwork attached to the land, and what is on it to the groundwork. */
    public Scene scene() {
        Changes changes = sited.scene().changes();
        for (final Stretch one : stretches) {
            changes = changes.set(one.work(), umbrella(one.banked().solid()), new Path(Stacked.LAND), new Frame(one
                    .banked().at())).set(one.name(), umbrella(one.laid().solid()), new Path(one.work()), new Frame(one
                            .laid().at().minus(one.banked().at())));
        }
        return changes.scene();
    }

    private Umbrella umbrella(final Massed solid) {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        final List<Umbrella> solids = solid.solids();
        for (int part = 0; part < solids.size(); part++) {
            parts.put("solid " + (part + 1), new Umbrella.Fitted(new Frame(), solids.get(part)));
        }
        return new Made(parts);
    }

    /** What there is at any spot, of the land and of the groundworks in it, those asked first. */
    public Earthly earthly() {
        final List<Work> works = new ArrayList<>(sited.works());
        stretches.forEach(one -> works.add(work(one)));
        return new Earthly(sited.natural(), works);
    }

    /** A stretch's groundwork as whoever asks about a spot has it, in the land's frame. */
    public Work work(final Stretch one) {
        final Stretch.Body banked = one.banked();
        return new Work(one.work(), one.dug(), banked.solid().solids().stream().map(solid -> new Plain(new Bounds(solid
                .bounds().least().plus(banked.at()), solid.bounds().most().plus(banked.at())), spot -> solid.form()
                        .orElseThrow().off(spot.minus(banked.at())))).toList());
    }
}
