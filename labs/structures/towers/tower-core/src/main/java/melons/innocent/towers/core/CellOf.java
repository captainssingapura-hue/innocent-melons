package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;

import java.util.List;

/**
 * The opening a panel fills: from where it is, and from the skeleton and the envelope of the building it is attached
 * to.
 */
public record CellOf(Attribute of, Attribute where, Attribute skeleton, Attribute envelope) implements Derivation {

    @Override
    public String name() {
        return "the cell of a wall panel";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(of, where)), new Theirs(0, 0, List.of(skeleton, envelope)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> theirs = told.all(1, ValueObject.class);
        return new Seated((Skeleton) theirs.get(0), (Where) told.all(0, ValueObject.class).get(1)).cell(
                (Envelope) theirs.get(1));
    }
}
