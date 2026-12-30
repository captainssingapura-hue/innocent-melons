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
import melons.innocent.core.scene.Blocks;
import melons.innocent.core.scene.Boxes;
import melons.innocent.grounds.core.Pad;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.towers.core.Bearings;
import melons.innocent.towers.core.Generic;
import melons.innocent.towers.walk.Stand;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The buildings of one kind sited on a land, with their groundworks: the kind, its buildings as they stand, a
 * groundwork that asks a building of that kind where it bears, and all of it worked out together by one plan. Each
 * kind of building on a land is worked out so, apart from the others; nothing here is told of any other kind.
 */
final class Kinded {

    private final Generic kind;
    private final Groundwork work;
    private final Stand stand;
    private final Resolved resolved;

    /** The buildings of {@code stand}, on the plots of them in {@code plots}, on {@code natural}, as it lies. */
    Kinded(final Generic kind, final Stand stand, final List<Sited.Plot> plots, final Relief natural) {
        this.kind = kind;
        this.work = new Groundwork(kind);
        this.stand = stand;
        this.resolved = worked(plots, natural);
    }

    Stand stand() {
        return stand;
    }

    private Id id(final Sited.Plot plot) {
        return new Id(work.kind(), plot.work());
    }

    private Resolved worked(final List<Sited.Plot> plots, final Relief natural) {
        final Map<Attribute, Slot> slots = new HashMap<>(kind.all());
        slots.putAll(work.slots());
        final Plan plan = new Plan(slots);
        final Map<Id, Existence> works = new HashMap<>();
        final List<Ask> asks = new ArrayList<>();
        for (final Sited.Plot plot : plots) {
            asks.add(new Ask(plot.stood().existence().id(), kind.bears()));
            if (plot.filled().isPresent()) {
                final Existence one = work.existence(plot.work(), Map.of(work.of(), plot.stood().existence().id(),
                        work.site(), plot.site(), work.land(), natural, work.filled(), plot.filled().get()));
                works.put(one.id(), one);
                List.of(work.anchors(), work.cut(), work.takes(), work.pit(), work.boxes(), work.solid(), work.faces())
                        .forEach(asked -> asks.add(new Ask(one.id(), asked)));
            }
        }
        final Resolved answers = new Resolver(plan, wanted -> {
            final Map<Id, Existence> all = new HashMap<>(stand.matrix().existences(kind).found(wanted));
            wanted.stream().filter(works::containsKey).forEach(id -> all.put(id, works.get(id)));
            return all;
        }).resolved(asks);
        final List<String> problems = new ArrayList<>(answers.problems());
        problems.addAll(new Fit(work.contracts(), plan).problems(stand.moves(), work.offers()));
        if (!problems.isEmpty()) {
            throw new IllegalStateException(String.join("; ", problems));
        }
        return answers;
    }

    /** Where a plot's building bears, in the building's own frame. */
    Bearings bears(final Sited.Plot plot) {
        return resolved.value(new Ask(plot.stood().existence().id(), kind.bears()), Bearings.class).orElseThrow();
    }

    Anchors anchors(final Sited.Plot plot) {
        return resolved.value(new Ask(id(plot), work.anchors()), Anchors.class).orElseThrow();
    }

    /** What the groundwork of a plot cuts out of the land. */
    Pad cut(final Sited.Plot plot) {
        return resolved.value(new Ask(id(plot), work.cut()), Pad.class).orElseThrow();
    }

    /** What ground the groundwork of a plot takes. */
    Claim takes(final Sited.Plot plot) {
        return resolved.value(new Ask(id(plot), work.takes()), Claim.class).orElseThrow();
    }

    /** What the groundwork of a plot digs under its building's foot besides. */
    List<Pad> pits(final Sited.Plot plot) {
        return resolved.value(new Ask(id(plot), work.pit()), Pits.class).orElseThrow().all();
    }

    Bounds block(final Sited.Plot plot) {
        return resolved.value(new Ask(id(plot), work.boxes()), Boxes.class).orElseThrow().round();
    }

    Faces faces(final Sited.Plot plot) {
        return resolved.value(new Ask(id(plot), work.faces()), Faces.class).orElseThrow();
    }

    List<Bounds> solid(final Sited.Plot plot) {
        return resolved.value(new Ask(id(plot), work.solid()), Blocks.class).orElseThrow().all();
    }
}
