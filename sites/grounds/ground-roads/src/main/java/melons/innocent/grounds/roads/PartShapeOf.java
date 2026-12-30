package melons.innocent.grounds.roads;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Boxes;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.ForkWorks;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.dressing.Dressing;

import hue.captains.singapura.tao.ontology.ValueObject;

import java.util.List;
import java.util.Optional;

/**
 * An aspect of a part of a section, from its top, its lanes, what it is dressed and surfaced with: the pavement between
 * its two edges, as thick everywhere, with a kerb along either, a barrier beyond that, and its lines. Its underside is
 * the pavement's and its kerbs', and is over the sea; the others are in its own frame, which begins at the left corner
 * of where the pavement begins.
 */
record PartShapeOf(Attribute top, Attribute stated, Attribute reach, Attribute dressing, Attribute carried,
                   Attribute surfacing, Which which)
        implements Derivation {

    private static final double METRE = 100;

    /** Which aspect. */
    enum Which { UNDERSIDE, BOXES, SOLID, FACES }

    @Override
    public String name() {
        return "an aspect of a part of a road: " + which.name().toLowerCase();
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(top, stated, reach, dressing, carried, surfacing)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Breadth over = (Breadth) given.get(0);
        final Surfacing surfacing = (Surfacing) given.get(5);
        final double begins = ((Reach) given.get(2)).from() * METRE;
        final Dressed dressed = new Dressed(over.from(over.begins()), (Dressing) given.get(3), ((Carried) given.get(4))
                .on(), surfacing, begins);
        return switch (which) {
            case UNDERSIDE -> new Dressed(over, dressed.dressing(), dressed.on(), surfacing, begins).underside();
            case BOXES -> new Boxes(dressed.solid(Optional.empty()).boxes());
            case SOLID -> dressed.solid(curving((Section) given.get(1), over));
            case FACES -> new Faces(List.of(), dressed.faces(lines((Section) given.get(1), (Reach) given.get(2),
                    dressed, over.begins())));
        };
    }

    /** Its top as the section's own line has it: of one that parts, or that others come to, nothing is said. */
    private Optional<Curving> curving(final Section section, final Breadth over) {
        return section.works() instanceof PlainWorks works ? Optional.of(new Curving(works, over.places(), over
                .begins())) : Optional.empty();
    }

    /** The lines along it, in its own frame. */
    private List<Ruling.Line> lines(final Section section, final Reach reached, final Dressed dressed,
                                    final Spot begins) {
        final Ruling ruling = new Ruling(dressed.dressing().marks());
        return switch (section) {
            case PlainSection plain -> ruling.across(dressed.top().whole(), plain.lanes());
            case ForkSection fork -> {
                final ForkWorks works = new ForkWorks(fork);
                yield ruling.along(works.ruled(new Fineness().apart(), reached.from() * METRE, Math.min(works.length(),
                        reached.to() * METRE)), begins);
            }
            case JunctionSection junction -> throw new IllegalArgumentException(junction.name() + " is no road");
        };
    }
}
