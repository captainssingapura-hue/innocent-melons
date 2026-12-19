package melons.innocent.maps.aotai.road;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Given;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * The road along the ridge as it is specified so far, from its west end by 鳌山: a stretch along the mountain to each
 * ramp, and round that. One road, its two carriageways two rows of sections. Nothing here knows the land: what is said
 * was chosen with it in mind, and is kept.
 */
public record RidgeRoads() implements StatelessFunctionalObject {

    /** What the road is called. */
    public static final String NAME = "Ao-Tai Road";
    private static final String RAMP = " round ramp ";

    /** Its ramps, from the west: down at the crest's km 9.9, and up at its 17.875, its 25.85 and its 30.4. */
    public List<Ramp> ramps() {
        return List.of(new Ramp(-3_488.9, -3_306.7, 120, 3_350, 3_230, 7, 60, 76),
                new Ramp(3_297.7, -4_703.9, 127, 3_086, 3_284, 12, 60, 76),
                new Ramp(10_308.3, -5_656.3, 95, 3_251, 3_333, 5, 60, 76),
                new Ramp(13_498.5, -4_093.8, 90, 3_263, 3_378, 7, 60, 76));
    }

    /** The {@code k}th stretch from the west of one carriageway, counted from one: as far as the {@code k}th ramp. */
    public Carriageway stretch(final int k, final boolean westbound) {
        final String way = westbound ? "Westbound" : "Eastbound";
        return new Written().read(way.toLowerCase(Locale.ROOT) + "-" + k + ".txt", way + " " + k, westbound);
    }

    /** That as it goes between its ramps. */
    public Trace trace(final int k, final boolean westbound) {
        return stretch(k, westbound).trace(k > 1 ? Optional.of(ramps().get(k - 2)) : Optional.empty(), ramps().get(k
                - 1));
    }

    /** The carriageway going east or west, the way it goes: along the mountain, and round each ramp. */
    public List<Trace> along(final boolean westbound) {
        final List<Trace> along = new ArrayList<>();
        for (int k = 1; k <= ramps().size(); k++) {
            along.add(trace(k, westbound));
            along.add(ramps().get(k - 1).wound((westbound ? "Westbound" : "Eastbound") + RAMP + k, westbound));
        }
        return westbound ? along.reversed() : along;
    }

    /** All of it, in sections: those round a ramp of the class that winds. */
    public RoadMap map() {
        final Owned.Owner road = new Owned.Owner.OfRoad(NAME);
        return new RoadMap(List.of(new Road(NAME, RidgeRoad.ALONG)), List.of(), Stream.of(false, true).flatMap(way ->
                along(way).stream()).flatMap(trace -> trace.cut(List.of(), road).sections().stream().map(one -> trace
                        .name().contains(RAMP) ? new Owned(one.section(), road, new Given.Stated<>(RidgeRoad.WINDING))
                        : one)).toList());
    }
}
