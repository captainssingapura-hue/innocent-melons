package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.scene.Blocks;

import java.util.List;

/** What a tower is made of, as blocks: each piece of what holds it up, as far as it is built. */
public record SolidOf(Attribute skeleton, Attribute built) implements Derivation {

    @Override
    public String name() {
        return "the solid of a tower";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton, built)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Skeleton frame = (Skeleton) given.get(0);
        return new Blocks(new Frame(frame, new Progress(frame, (Built) given.get(1))).panels().stream().map(
                piece -> piece.box()).toList());
    }
}
