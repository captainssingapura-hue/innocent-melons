package melons.innocent.grounds.roads;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Trench;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.road.sections.Section;

import java.util.List;
import java.util.Map;

/**
 * A section of road on its groundwork, from the specifications of the two and nothing else. Each is worked out apart
 * from the other; that they fit was seen to when the groundwork was written.
 *
 * @param section the section
 * @param bed     its groundwork
 * @param datum   how high over the sea the land's height of nothing is, in centimetres
 */
public record LaidSection(Section section, Bed bed, double datum) implements Laying {

    @Override
    public Stretch on(final Relief natural) {
        final Spot sea = new Spot(0, datum, 0);
        final RoadGroundwork work = new RoadGroundwork();
        final Existence under = work.existence(bed.name(), Map.of(work.stated(), bed, work.land(), natural, work
                .datum(), new Datum(datum)));
        final Resolved earth = worked(work.slots(), under, List.of(work.dug(), work.solid(), work.faces()));
        final Spot at = bed.begins().minus(sea);
        final RoadSection road = new RoadSection();
        final Existence over = road.existence(section.name(), Map.of(road.stated(), section));
        final Resolved laid = worked(road.slots(), over, List.of(road.solid(), road.faces()));
        return new Stretch(section.name(), had(earth, under, work.dug(), Trench.class).from(new Spot(0, 0, 0).minus(
                at)), new Stretch.Body(at, had(earth, under, work.solid(), Mass.class), had(earth, under, work.faces(),
                        Faces.class)), new Stretch.Body(new Edges(section).begins().minus(sea), had(laid, over, road
                                .solid(), Mass.class), had(laid, over, road.faces(), Faces.class)));
    }

    private Resolved worked(final Map<Attribute, Slot> slots, final Existence one, final List<Attribute> asked) {
        final Resolved worked = new Resolver(new Plan(slots), wanted -> Map.of(one.id(), one)).resolved(asked.stream()
                .map(attribute -> new Ask(one.id(), attribute)).toList());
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
