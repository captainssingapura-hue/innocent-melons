package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Faces;

import java.util.List;

/** How the faces of something fitted to a pitch are laid out, in its own frame: from the size of the pitch it is on. */
public record FittingFacesOf(Attribute of, Attribute size, Fitting fitting) implements Derivation {

    @Override
    public String name() {
        return "the faces of a pitch's " + fitting.name().toLowerCase();
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(of)), new Theirs(0, 0, List.of(size)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Marked marked = new Marked(told.one(1, PitchSize.class));
        return new Faces(fitting == Fitting.LINES ? marked.lines() : marked.goal());
    }
}
