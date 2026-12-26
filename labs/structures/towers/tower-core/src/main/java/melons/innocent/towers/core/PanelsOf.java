package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;

import java.util.ArrayList;
import java.util.List;

/** Where a tower has panels, from its skeleton. */
public record PanelsOf(Attribute skeleton) implements Derivation {

    @Override
    public String name() {
        return "the panels of a tower";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Skeleton frame = told.one(0, Skeleton.class);
        final List<Where> all = new ArrayList<>();
        for (final Side side : Side.values()) {
            final int bays = (side.across() ? frame.across() : frame.along()).size() - 1;
            for (int storey = 0; storey < frame.storeys(); storey++) {
                for (int bay = 0; bay < bays; bay++) {
                    all.add(new Where(side, storey, bay));
                }
            }
        }
        return new Panels(all);
    }
}
