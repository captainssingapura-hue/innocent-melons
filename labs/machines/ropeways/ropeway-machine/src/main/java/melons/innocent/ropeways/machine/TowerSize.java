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
 * What a tower's shape goes by: how high it holds the rope where it stands, and how far apart its lift's ropes run.
 *
 * @param line   the tower's line
 * @param stands where the tower stands
 * @param lift   a line's lift
 */
public record TowerSize(Attribute line, Attribute stands, Attribute lift) implements Derivation {

    @Override
    public String name() {
        return "a tower's size";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(line, stands)), new Theirs(0, 0, List.of(lift)));
    }

    @Override
    public ValueObject computed(final Told told) {
        return new Size(((Tower) told.all(0, ValueObject.class).get(1)).high(), told.one(1, Lift.class).gauge());
    }
}
