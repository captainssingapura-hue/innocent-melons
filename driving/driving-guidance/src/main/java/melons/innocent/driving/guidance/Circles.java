package melons.innocent.driving.guidance;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.sections.Joint;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.JunctionWorks;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;

import java.util.Optional;

/**
 * Which junctions are a roundabout's: those that a way leads through, on round the same intersection, and back into.
 *
 * @param map the roads
 */
record Circles(MapWorks map) implements Scalar {

    /** More junctions than any roundabout has, and what is between them. */
    private static final int MANY = 64;

    /** Whether a section is a junction that a roundabout goes on round through. */
    boolean on(final String section) {
        if (!(map.works().get(section) instanceof JunctionWorks junction)) {
            return false;
        }
        return junction.spec().leads().stream().anyMatch(lead -> round(section, lead));
    }

    private boolean round(final String section, final JunctionSection.Lead lead) {
        Optional<Joint> at = out(section, lead.goes());
        for (int k = 0; k < MANY && at.isPresent(); k++) {
            final Joint in = at.get();
            if (in.section().equals(section)) {
                return in.road().equals(lead.comes());
            }
            if (!map.owned(in.section()).of().equals(map.owned(section).of())) {
                return false;
            }
            final Optional<String> goes = map.works().get(in.section()) instanceof JunctionWorks junction ? junction
                    .spec().leads().stream().filter(one -> one.comes().equals(in.road())).map(
                            JunctionSection.Lead::goes).findFirst() : Optional.of(Way.MAIN);
            at = goes.flatMap(end -> out(in.section(), end));
        }
        return false;
    }

    private Optional<Joint> out(final String section, final String goes) {
        final Works works = map.works().get(section);
        return map.next(new Joint(section, goes, works.out(goes)));
    }
}
