package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.motion.Spot;

import java.util.List;

/** What is attached to a pitch and where, from its size: its lines, and a goal on the middle of each goal line. */
public record FixturesOf(Attribute size, Kind lines, Kind goal) implements Derivation {

    @Override
    public String name() {
        return "what is attached to a pitch";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(size)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final double along = told.one(0, PitchSize.class).length() / 2;
        return new Fixtures(List.of(new Fixed(lines, "lines", new Spot(0, 0, 0), false),
                new Fixed(goal, "goal near", new Spot(0, 0, -along), false),
                new Fixed(goal, "goal far", new Spot(0, 0, along), true)));
    }
}
