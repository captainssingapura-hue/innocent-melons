package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.tracing.Trace;

import java.io.File;
import java.util.List;
import java.util.Optional;

/**
 * Every road in OpenStreetMap extracts as the map has it, made or not: to be seen beneath those that are.
 *
 * @param middle where the map's middle is
 */
public record Underlay(Middle middle) implements StatelessFunctionalObject {

    /** Their lines, in centimetres from the middle. */
    public List<Trace> of(final List<File> extracts) throws Exception {
        return new Extract(middle, Optional::of, false).ways(extracts).stream().map(way -> new Trace(way.places()))
                .toList();
    }
}
