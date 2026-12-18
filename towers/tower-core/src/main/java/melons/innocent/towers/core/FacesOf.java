package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;

import java.util.ArrayList;
import java.util.List;

/** How a tower's faces are laid out: what holds it up, and what closes it in, as far as each is built and whole. */
public record FacesOf(Attribute skeleton, Attribute envelope, Attribute built, Attribute wear) implements Derivation {

    @Override
    public String name() {
        return "the faces of a tower";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton, envelope, built, wear)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Skeleton frame = (Skeleton) given.get(0);
        final Progress progress = new Progress(frame, (Built) given.get(2));
        final List<Panel> panels = new ArrayList<>(new Frame(frame, progress).panels());
        panels.addAll(new Skin(frame, (Envelope) given.get(1), progress, (Wear) given.get(3)).panels());
        return new Faces(panels);
    }
}
