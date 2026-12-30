package melons.innocent.grounds.roads;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.Section;

import hue.captains.singapura.tao.ontology.ValueObject;

import java.util.List;

/**
 * The top of a part of a section, over the sea, from the section's specification and from where to where along it the
 * part is: straight from place to place, as finely as is asked and as the road bends.
 */
record TopOf(Attribute stated, Attribute reach, Attribute fineness) implements Derivation {

    @Override
    public String name() {
        return "the top of a part of a road";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(stated, reach, fineness)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> own = told.all(0, ValueObject.class);
        final Lengthwise works = (Lengthwise) ((Section) own.get(0)).works();
        return new Finely(works, (Reach) own.get(1), (Fineness) own.get(2)).top();
    }
}
