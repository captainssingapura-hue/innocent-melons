package melons.innocent.ropeways.machine;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;

import java.util.List;

/**
 * Where a tower stands: as its line has it.
 *
 * @param line   the tower's line
 * @param number which of the line's towers it is
 * @param held   what holds a line's rope up
 */
public record TowerStands(Attribute line, Attribute number, Attribute held) implements Derivation {

    @Override
    public String name() {
        return "where its line has a tower";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(line, number)), new Theirs(0, 0, List.of(held)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final int which = ((Towers.Number) told.all(0, ValueObject.class).get(1)).at();
        final List<Tower> all = told.one(1, Held.class).towers();
        if (which < 0 || which >= all.size()) {
            throw new IllegalArgumentException("the line has " + all.size() + " towers, and this is none of them");
        }
        return all.get(which);
    }
}
