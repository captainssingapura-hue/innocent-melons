package melons.innocent.grounds.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import java.util.List;
import java.util.Map;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.roads.finding.Moved;
import melons.innocent.grounds.roads.finding.RoadGroundworks;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.spec.Requirement;

/**
 * A road that is a whole network by itself: of one section, meeting no other.
 *
 * @param section  the whole of it
 * @param asked    the class of road it is
 * @param dressed  what it has besides its pavement
 * @param surfaced what it is surfaced with
 * @param datum    how high over the sea the land's height of nothing is, in centimetres
 */
public record LoneRoad(PlainSection section, Requirement asked, Dressing dressed, Surfacing surfaced, double datum)
        implements Scalar {

    /** It as a map of roads: the one. */
    private RoadMap map() {
        return new RoadMap(List.of(new Road(section.name(), asked)), List.of(), List.of(new Owned(section,
                new Owned.Owner.OfRoad(section.name()))));
    }

    /**
     * What is to be under it, found on the land as it lies, to be written down, with no more earth {@code moved} than
     * is said.
     */
    public List<Supporting> found(final Relief land, final Moved moved) {
        return new RoadGroundworks(map(), dressed, land, datum, Map.of(asked, surfaced), moved).found();
    }

    /** It on what is written down for it. */
    public LaidMap laid(final List<Supporting> written) {
        return new LaidMap(map(), written, dressed, datum, Map.of(asked, surfaced));
    }
}
