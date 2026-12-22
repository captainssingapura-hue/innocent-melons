package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Faces;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Every generic building may be let, with nothing said of it by its kind: a tower, which says nothing of units, has a
 * unit to each division of each storey from its skeleton, the street's left at its most across, none taken unless
 * said; and taking units leaves out what it has in their fronts and nothing of its structure.
 */
class LettableTest {

    private final Tower tower = new Tower();

    private <V extends ValueObject> V asked(final Taken taken, final Attribute what, final Class<V> as) {
        final Existence one = tower.existence("a tower", Map.of(tower.footprint(), new Footprint(4, 4, 600),
                tower.storeys(), new Storeys(3, 450, 390), tower.taken(), taken));
        final Ask ask = new Ask(one.id(), what);
        return new Resolver(new Plan(tower.all()), wanted -> Map.of(one.id(), one)).resolved(List.of(ask)).value(ask,
                as).orElseThrow();
    }

    @Test
    void aTowerHasAUnitToEachDivisionOfEachStoreyFromItsSkeletonAndNoneTaken() {
        assertTrue(tower.all().containsKey(tower.units()) && tower.all().containsKey(tower.taken()));
        assertTrue(tower.own().keySet().stream().noneMatch(one -> one.equals(tower.units())), "its kind says none");
        final Units units = asked(new Taken(), tower.units(), Units.class);
        assertEquals(4, units.divisions());
        assertEquals(3, units.storeys());
        assertEquals(4 * 3, units.all().size());
        final Units.Unit left = units.all().stream().filter(unit -> unit.division() == 0 && unit.storey() == 1)
                .findFirst().orElseThrow();
        assertEquals(1_200 - 40, left.room().most().across(), 1e-9, "the street's left, within its column");
        assertEquals(1_200 - 600 + 40, left.room().least().across(), 1e-9);
        assertEquals(450, left.room().least().up(), 1e-9, "from the first floor's top");
        assertEquals(new Taken(), new Taken(List.of()));
    }

    @Test
    void takingUnitsLeavesNothingOfItsStructureOut() {
        final Faces made = asked(new Taken(), tower.faces(), Faces.class);
        final Faces taken = asked(new Taken(List.of(new Taken.At(0, 0), new Taken.At(2, 1))), tower.faces(),
                Faces.class);
        assertEquals(made.panels().size(), taken.panels().size(), "its floors, columns and core are no unit's front");
    }
}
