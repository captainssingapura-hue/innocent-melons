package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.towers.core.Skeleton;

import java.util.List;

/** What a house's frame is made of, from its skeleton, what it is of and the roof it is to carry. */
public record HouseFrameOf(Attribute skeleton, Attribute frame, Attribute roof) implements Derivation {

    @Override
    public String name() {
        return "the frame of a house";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton, frame, roof)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        return new Carpentry(new Roofline((Skeleton) given.get(0), (Framed) given.get(1), (Gable) given.get(2)))
                .fabric();
    }
}
