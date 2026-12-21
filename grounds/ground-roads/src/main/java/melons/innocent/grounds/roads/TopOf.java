package melons.innocent.grounds.roads;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Strip;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.Section;
import melons.innocent.road.spec.Pose;

import java.util.List;
import java.util.stream.IntStream;

/**
 * The top of a part of a section, over the sea, from the section's specification and from where to where along it the
 * part is: straight from place to place, four metres apart at most.
 */
record TopOf(Attribute stated, Attribute reach) implements Derivation {

    private static final double METRE = 100;
    static final double APART = 400;

    @Override
    public String name() {
        return "the top of a part of a road";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(stated, reach)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> own = told.all(0, ValueObject.class);
        final Lengthwise works = (Lengthwise) ((Section) own.get(0)).works();
        final Reach reached = (Reach) own.get(1);
        final List<List<Spot>> lines = works.lines(APART, reached.from() * METRE, Math.min(works.length(), reached.to()
                * METRE)).stream().map(this::spots).toList();
        return new Breadth(IntStream.range(1, lines.size()).mapToObj(k -> new Strip(lines.get(k - 1), lines.get(k)))
                .toList());
    }

    private List<Spot> spots(final List<Pose> side) {
        return side.stream().map(at -> new Spot(at.x(), at.up(), at.z())).toList();
    }
}
