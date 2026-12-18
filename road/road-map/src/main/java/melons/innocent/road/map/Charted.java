package melons.innocent.road.map;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.mapping.MappedRoads;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.tracing.Trace;

import java.util.List;
import java.util.Objects;

/**
 * What there is to draw a map of.
 *
 * @param title     what it is called
 * @param roads     the roads, as made from a map
 * @param standards what they are to keep to
 * @param whole     how it is looked at to see all of it
 * @param places    places named on it
 * @param under     other roads there, not made yet, as the map they come from has them: only to be seen beneath
 */
public record Charted(String title, MappedRoads roads, Standards standards, Looking whole, List<Named> places,
                      List<Trace> under) implements Scalar {

    public Charted {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(roads, "roads");
        Objects.requireNonNull(standards, "standards");
        Objects.requireNonNull(whole, "whole");
        places = List.copyOf(places);
        under = List.copyOf(under);
    }
}
