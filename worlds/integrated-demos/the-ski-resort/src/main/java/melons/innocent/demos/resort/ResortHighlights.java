package melons.innocent.demos.resort;

import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.works.Highlighted;
import melons.innocent.grounds.works.Highlights;
import melons.innocent.road.runs.Area;

import java.util.List;

/**
 * The resort's marked areas as they are picked out on its land: each area's outline, which is said in degrees, in the
 * land's own centimetres across and along from its middle, east and north.
 *
 * @param place the resort's place
 * @param areas its marked areas
 */
public record ResortHighlights(Place place, List<Area> areas) {

    /** Those of the resort itself. */
    public ResortHighlights() {
        this(new ResortBase().place(), new ResortAreas().areas());
    }

    /** One area on the land. */
    public Highlighted on(final Area area) {
        return new Highlighted(area.name(), area.outline().stream().mapToDouble(corner -> (corner.east()
                - place.east()) * place.eastward() * 100).toArray(), area.outline().stream().mapToDouble(corner ->
                (corner.north() - place.north()) * place.northward() * 100).toArray());
    }

    /** All of them, to stand beside what else is on {@code land}. */
    public Highlights beside(final Relief land) {
        return new Highlights(land, areas.stream().map(this::on).toList());
    }
}
