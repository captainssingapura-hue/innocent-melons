package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Boxes;

import java.util.List;

/**
 * The boxes a tower is inside: one round each piece of what holds it up, so that whatever is small enough goes between
 * its floors and its columns wherever no panel closes it in. From its skeleton and how much is built alone.
 */
public record BoxesOf(Attribute skeleton, Attribute built) implements Derivation {

    @Override
    public String name() {
        return "the boxes of a tower";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton, built)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Skeleton frame = (Skeleton) given.get(0);
        final Progress progress = new Progress(frame, (Built) given.get(1));
        final List<Bounds> boxes = new Frame(frame, progress).panels().stream().map(Panel::box).toList();
        return new Boxes(boxes);
    }
}
