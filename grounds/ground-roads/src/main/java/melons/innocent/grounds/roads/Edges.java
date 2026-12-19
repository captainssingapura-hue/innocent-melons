package melons.innocent.grounds.roads;

import melons.innocent.core.motion.Spot;
import melons.innocent.road.sections.Section;
import melons.innocent.road.spec.Pose;

import java.util.List;

/** The two edges of a section's top, straight from place to place along it, in its own frame. */
public record Edges(Section section) {

    /** How far apart the places are along it at most, in centimetres. */
    private static final double APART = 400;

    private List<Pose> side(final int side) {
        return section.works().sides(APART).get(side);
    }

    /** Where its own frame begins: the left edge of where it begins, in centimetres and over the sea. */
    public Spot begins() {
        return spot(side(0).getFirst());
    }

    public List<Spot> left() {
        return own(side(0));
    }

    public List<Spot> right() {
        return own(side(1));
    }

    private List<Spot> own(final List<Pose> side) {
        final Spot begins = begins();
        return side.stream().map(at -> spot(at).minus(begins)).toList();
    }

    private Spot spot(final Pose at) {
        return new Spot(at.x(), at.up(), at.z());
    }
}
