package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.towers.core.Bearings;
import melons.innocent.towers.core.Skeleton;

import java.util.List;

/** Where a house bears on what is under it: on the foot of each of its posts and nowhere else. */
public record HouseBearsOf(Attribute skeleton, Attribute frame) implements Derivation {

    @Override
    public String name() {
        return "where a house bears";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton, frame)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        return new Bearings(new Posts((Skeleton) given.get(0), (Framed) given.get(1)).standing(0, 0));
    }
}
