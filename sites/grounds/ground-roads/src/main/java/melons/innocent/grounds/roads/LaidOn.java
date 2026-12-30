package melons.innocent.grounds.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Area;
import melons.innocent.grounds.core.Begun;
import melons.innocent.grounds.core.Digs;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Tops;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.grounds.core.growing.Part;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.grounds.works.under.Datum;
import melons.innocent.grounds.works.under.Supported;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.grounds.works.under.Underworks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Things that are paved laid on a groundwork, whatever either is: each asked for what it is from what is stated of it,
 * the groundwork asking them for their undersides.
 *
 * @param kind  the kind of thing they are
 * @param parts them
 * @param datum how high over the sea the land's height of nothing is, in centimetres
 */
record LaidOn(Paved kind, List<Existence> parts, double datum) {

    LaidOn {
        parts = List.copyOf(parts);
    }

    /** The underside of each, over the sea. */
    <V extends Scalar> List<V> undersides(final Class<V> as) {
        final Resolved worked = worked(kind.slots(), parts, parts.stream().map(part -> new Ask(part.id(), kind
                .underside())).toList());
        return parts.stream().map(part -> had(worked, part, kind.underside(), as)).toList();
    }

    private Existence under(final Supporting work, final Underworks earth, final Relief natural) {
        return earth.existence(work.name(), Map.of(earth.stated(), work, earth.supported(), new Supported(parts.stream()
                .map(Existence::id).toList()), earth.land(), natural, earth.datum(), new Datum(datum)));
    }

    /** What is dug for it on {@code natural}, in the land's frame, and nothing else of it. */
    Digs dug(final Supporting work, final Underworks earth, final Relief natural) {
        final Existence under = under(work, earth, natural);
        final Resolved worked = worked(earth, under, List.of(new Ask(under.id(), earth.dug()), new Ask(under.id(), earth
                .bed())));
        return had(worked, under, earth.dug(), Digs.class).from(new Spot(0, 0, 0).minus(begins(worked, under, earth
                .bed())));
    }

    /** All of it on {@code natural}, {@code earth} being the kind of groundwork that {@code work} is. */
    Stretch on(final Supporting work, final Underworks earth, final Relief natural) {
        final Existence under = under(work, earth, natural);
        final List<Ask> asks = new ArrayList<>();
        List.of(earth.bed(), earth.dug(), earth.takes(), earth.solid(), earth.faces()).forEach(one -> asks.add(
                new Ask(under.id(), one)));
        earth.earth().ifPresent(one -> asks.add(new Ask(under.id(), one)));
        parts.forEach(part -> List.of(kind.top(), kind.solid(), kind.faces()).forEach(one -> asks.add(new Ask(part.id(),
                one))));
        final Resolved worked = worked(earth, under, asks);
        final Spot at = begins(worked, under, earth.bed());
        final Spot back = new Spot(0, 0, 0).minus(at);
        return new Stretch(work.name(), had(worked, under, earth.dug(), Digs.class).from(back)
                .lengths(), new Stretch.Body(at, had(worked, under, earth.solid(), Mass.class), had(worked, under, earth
                        .faces(), Faces.class)), parts.stream().map(part -> new Stretch.Laid(part.id().address(),
                                new Stretch.Body(begins(worked, part, kind.top()), had(worked, part, kind.solid(),
                                        Mass.class), had(worked, part, kind.faces(), Faces.class)))).toList(), earth
                .earth().map(one -> had(worked, under, one, Tops.class).flats().stream().map(flat -> flat.from(back))
                        .toList()).orElse(List.of()), had(worked, under, earth.takes(), Claim.class).from(back)
                        .and(Part.Is.SPANNED, tops(worked)));
    }

    /**
     * The tops of all of them, in the land's frame. The ground under what lies on a groundwork is that one's too: where
     * a road parts, its end is bent, and reaches past what it lies on.
     */
    private List<Flat> tops(final Resolved worked) {
        final Spot sea = new Spot(0, datum, 0);
        return parts.stream().map(part -> had(worked, part, kind.top(), Scalar.class)).flatMap(top -> switch (top) {
            case Breadth over -> over.from(sea).flats().stream();
            case Area area -> area.from(sea).flats().stream();
            default -> throw new IllegalArgumentException("a top of no form known here: " + top);
        }).toList();
    }

    /** Where the frame of something begins that has {@code surface}, in the land's. */
    private Spot begins(final Resolved worked, final Existence one, final Attribute surface) {
        return ((Begun) had(worked, one, surface, Scalar.class)).begins().minus(new Spot(0, datum, 0));
    }

    /** What is asked of a groundwork, {@code under}, and of all that lies on it. */
    private Resolved worked(final Underworks earth, final Existence under, final List<Ask> asks) {
        final Map<Attribute, Slot> slots = new HashMap<>(kind.slots());
        slots.putAll(earth.slots());
        final List<Existence> all = new ArrayList<>(parts);
        all.add(under);
        return worked(slots, all, asks);
    }

    private Resolved worked(final Map<Attribute, Slot> slots, final List<Existence> all, final List<Ask> asks) {
        final Map<Id, Existence> known = new HashMap<>();
        all.forEach(one -> known.put(one.id(), one));
        final Resolved worked = new Resolver(new Plan(slots), wanted -> known).resolved(asks);
        if (!worked.problems().isEmpty()) {
            throw new IllegalStateException(String.join("; ", worked.problems()));
        }
        return worked;
    }

    private <V extends ValueObject> V had(final Resolved worked, final Existence one, final Attribute asked,
                                          final Class<V> as) {
        return worked.value(new Ask(one.id(), asked), as).orElseThrow();
    }
}
