package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Faces;

import java.util.List;

/** How a tower's own faces are laid out: what holds it up, as far as it is built. Its panels say theirs. */
public record FacesOf(Attribute skeleton, Attribute built) implements Derivation {

    @Override
    public String name() {
        return "the faces of a tower";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton, built)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Skeleton frame = (Skeleton) given.get(0);
        return new Faces(new Frame(frame, new Progress(frame, (Built) given.get(1))).panels());
    }
}
