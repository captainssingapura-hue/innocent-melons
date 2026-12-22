package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Units;

import java.util.ArrayList;
import java.util.List;

/**
 * The sub-units a row of shop houses offers to be let: the room of each bay in each storey, within the walls about
 * it, as the row stands. What is let in them is no concern of the row's.
 */
public record RowUnitsOf(Attribute skeleton, Attribute arcade) implements Derivation {

    @Override
    public String name() {
        return "the units of a row of shop houses";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton, arcade)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Skeleton frame = (Skeleton) given.get(0);
        final Bays bays = new Bays(frame, (Arcade) given.get(1));
        final List<Units.Unit> all = new ArrayList<>();
        for (int storey = 0; storey < frame.storeys(); storey++) {
            for (int bay = 0; bay < bays.count(); bay++) {
                all.add(new Units.Unit(bay, storey, bays.stood(bays.room(bay, storey))));
            }
        }
        return new Units(all);
    }
}
