package melons.innocent.grounds.roads;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Area;
import melons.innocent.road.sections.JunctionSection;

import java.util.List;

/**
 * The top of a junction's ground, over the sea, from its specification: what is within its edge, straight from place to
 * place round its corners, and nowhere further than a centimetre from how they are specified.
 */
record JunctionTopOf(Attribute stated) implements Derivation {

    /** How far apart places along its edge are looked at, and how near to it what is made of them is. */
    private static final double APART = 400;
    private static final double NEAR = 1;

    @Override
    public String name() {
        return "the top of a junction";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(stated)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final JunctionSection junction = (JunctionSection) told.all(0, ValueObject.class).getFirst();
        return new Area(junction.works().outline(APART).stream().map(at -> new Spot(at.x(), at.up(), at.z())).toList())
                .simpler(NEAR);
    }
}
