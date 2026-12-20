package melons.innocent.grounds.roads;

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
import melons.innocent.grounds.core.Digs;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.grounds.works.under.BoxTunnel;
import melons.innocent.grounds.works.under.Bridge;
import melons.innocent.grounds.works.under.Datum;
import melons.innocent.grounds.works.under.Earthwork;
import melons.innocent.grounds.works.under.Earthworks;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.RoundTunnel;
import melons.innocent.grounds.works.under.SpiralTower;
import melons.innocent.grounds.works.under.Structures;
import melons.innocent.grounds.works.under.Supported;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.grounds.works.under.Surfaces;
import melons.innocent.grounds.works.under.Underworks;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.spec.CarrierType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A groundwork of any kind with the parts of a road that it supports on it, from what is specified of either and
 * nothing else.
 *
 * @param work  the groundwork
 * @param roads the road that each part it supports is of, in the same order
 * @param datum how high over the sea the land's height of nothing is, in centimetres
 */
public record LaidRoad(Supporting work, List<Of> roads, double datum) implements Laying {

    /**
     * A section, and what it has besides its pavement.
     *
     * @param section  the section
     * @param dressing that, as it is said of it, of its road or of its class
     */
    public record Of(PlainSection section, Dressing dressing) {
    }

    public LaidRoad {
        roads = List.copyOf(roads);
        if (roads.size() != work.supports().size()) {
            throw new IllegalArgumentException(work.name() + " supports parts of " + work.supports().size()
                    + " sections, and not of " + roads.size());
        }
    }

    /** The underside of each part it supports, over the sea. */
    public List<Strip> undersides() {
        final RoadPart road = new RoadPart();
        final List<Existence> parts = parts(road);
        final Resolved worked = worked(road.slots(), parts, parts.stream().map(part -> new Ask(part.id(), road
                .underside())).toList());
        return parts.stream().map(part -> worked.value(new Ask(part.id(), road.underside()), Strip.class)
                .orElseThrow()).toList();
    }

    /** What carries the road there. */
    private CarrierType on() {
        return switch (work) {
            case Earthwork earthwork -> CarrierType.EARTH;
            case Bridge bridge -> CarrierType.DECK;
            case BoxTunnel box -> CarrierType.TUNNEL;
            case RoundTunnel round -> CarrierType.TUNNEL;
            case SpiralTower tower -> CarrierType.DECK;
        };
    }

    private Underworks under(final RoadPart road) {
        final List<Attribute> undersides = List.of(road.underside());
        return switch (work) {
            case Earthwork earthwork -> new Earthworks(undersides);
            case Bridge bridge -> new Structures("bridge", undersides);
            case BoxTunnel box -> new Structures("box tunnel", undersides);
            case RoundTunnel round -> new Structures("round tunnel", undersides);
            case SpiralTower tower -> new Structures("spiral tower", undersides);
        };
    }

    private List<Existence> parts(final RoadPart road) {
        final List<Existence> parts = new ArrayList<>();
        for (int k = 0; k < roads.size(); k++) {
            final Part part = work.supports().get(k);
            if (!part.of().equals(roads.get(k).section().name())) {
                throw new IllegalArgumentException(work.name() + " supports " + part.name() + ", and not any of "
                        + roads.get(k).section().name());
            }
            final Of of = roads.get(k);
            parts.add(road.existence(part.name(), Map.of(road.stated(), of.section(), road.reach(), new Reach(part
                    .from(), part.to()), road.dressing(), of.dressing(), road.carried(), new Carried(on()))));
        }
        return parts;
    }

    @Override
    public Stretch on(final Relief natural) {
        final RoadPart road = new RoadPart();
        final List<Existence> parts = parts(road);
        final Underworks earth = under(road);
        final Existence under = earth.existence(work.name(), Map.of(earth.stated(), work, earth.supported(),
                new Supported(parts.stream().map(Existence::id).toList()), earth.land(), natural, earth.datum(),
                new Datum(datum)));
        final Map<Attribute, Slot> slots = new HashMap<>(road.slots());
        slots.putAll(earth.slots());
        final List<Existence> all = new ArrayList<>(parts);
        all.add(under);
        final List<Ask> asks = new ArrayList<>();
        List.of(earth.bed(), earth.dug(), earth.solid(), earth.faces()).forEach(one -> asks.add(new Ask(under.id(),
                one)));
        parts.forEach(part -> List.of(road.top(), road.solid(), road.faces()).forEach(one -> asks.add(new Ask(part.id(),
                one))));
        final Resolved worked = worked(slots, all, asks);
        final Spot at = had(worked, under, earth.bed(), Surfaces.class).begins().minus(new Spot(0, datum, 0));
        return new Stretch(work.name(), had(worked, under, earth.dug(), Digs.class).from(new Spot(0, 0, 0).minus(at))
                .lengths(), new Stretch.Body(at, had(worked, under, earth.solid(), Mass.class), had(worked, under, earth
                        .faces(), Faces.class)), parts.stream().map(part -> new Stretch.Laid(part.id().address(),
                                new Stretch.Body(begins(worked, part, road.top()), had(worked, part, road.solid(),
                                        Mass.class), had(worked, part, road.faces(), Faces.class)))).toList());
    }

    /** Where the frame of something whose surface is {@code strip} begins, in the land's. */
    private Spot begins(final Resolved worked, final Existence one, final Attribute strip) {
        return had(worked, one, strip, Strip.class).left().getFirst().minus(new Spot(0, datum, 0));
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
