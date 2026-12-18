package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Faces;

import java.util.List;

/**
 * How a trim's faces are laid out in its own frame: from where it is, and from the skeleton, the envelope, the top and
 * the corners of the tower it is attached to, and how far that tower's envelope has come.
 */
public record TrimFacesOf(Attribute of, Attribute where, Attribute skeleton, Attribute envelope, Attribute top,
                          Attribute corners, Attribute built) implements Derivation {

    @Override
    public String name() {
        return "the faces of a wall trim";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(of, where)), new Theirs(0, 0, List.of(skeleton, envelope, top, corners, built)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final TrimAt at = (TrimAt) told.all(0, ValueObject.class).get(1);
        final List<ValueObject> theirs = told.all(1, ValueObject.class);
        final Skeleton frame = (Skeleton) theirs.get(0);
        final Built built = (Built) theirs.get(4);
        // a corner goes up with the envelope, and the top is put on when the envelope is whole
        final double high = new Progress(frame, built).closedTop();
        if (high <= 0 || at.part() == TrimAt.Part.TOP && !built.whole()) {
            return new Faces(List.of());
        }
        return new Faces(new Trimmed(2 * (at.side().across() ? frame.wide() : frame.deep()), high,
                (Envelope) theirs.get(1), (Top) theirs.get(2), (Corners) theirs.get(3)).pieces(at));
    }
}
