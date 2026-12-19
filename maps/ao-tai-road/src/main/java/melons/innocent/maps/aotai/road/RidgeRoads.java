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
    private static final String TURN = "Where it turns back";

    /** Its ramps, from the west: down at the crest's km 9.9, and up at its 17.875, its 25.85, its 30.4 and its 34.6. */
    public List<Ramp> ramps() {
        return List.of(new Ramp(-3_488.9, -3_306.7, 120, 3_350, 3_230, 7, 60, 76),
                new Ramp(3_297.7, -4_703.9, 127, 3_086, 3_284, 12, 60, 76),
                new Ramp(10_308.3, -5_656.3, 95, 3_251, 3_333, 5, 60, 76),
                new Ramp(13_498.5, -4_093.8, 90, 3_263, 3_378, 7, 60, 76),
                new Ramp(16_983.2, -3_048, 48, 3_525, 3_624, 6, 60, 76));
    }

    /** Where it turns back, by the top of 拔仙台 and 11 m under that, which is left as it is. */
    public Turn turn() {
        return new Turn(19_577.3, -1_706.9, 36, 3_746, 60);
    }

    /** What each stretch comes to, from the west: the ramps, and last where the road turns back. */
    public List<Landing> landings() {
        final List<Landing> landings = new ArrayList<>(ramps());
        landings.add(turn());
        return landings;
    }

    /**
     * The {@code k}th stretch from the west of one carriageway, counted from one: as far as the {@code k}th landing.
     */
    public Carriageway stretch(final int k, final boolean westbound) {
        final String way = westbound ? "Westbound" : "Eastbound";
        return new Written().read(way.toLowerCase(Locale.ROOT) + "-" + k + ".txt", way + " " + k, westbound);
    }

    /** That as it goes between its ramps. */
    public Trace trace(final int k, final boolean westbound) {
        return stretch(k, westbound).trace(k > 1 ? Optional.of(ramps().get(k - 2)) : Optional.empty(), landings()
                .get(k - 1));
    }

    /**
     * The carriageway going east or west, the way it goes: along the mountain, and round each ramp. Where it turns back
     * is the last of the eastbound.
     */
    public List<Trace> along(final boolean westbound) {
        final List<Trace> along = new ArrayList<>();
        final String name = westbound ? "Westbound" : "Eastbound";
        for (int k = 1; k <= landings().size(); k++) {
            along.add(trace(k, westbound));
            if (landings().get(k - 1) instanceof Ramp ramp) {
                along.add(ramp.wound(name + RAMP + k, westbound));
            } else if (!westbound) {
                along.add(turn().turned(TURN));
            }
        }
        return westbound ? along.reversed() : along;
    }

    /**
     * All of it, a section to each stretch along the mountain, and to each way round a ramp and where it turns back,
     * which are of the class that winds: another begins only where something else is asked of the road.
     */
    public RoadMap map() {
        final Owned.Owner road = new Owned.Owner.OfRoad(NAME);
        return new RoadMap(List.of(new Road(NAME, RidgeRoad.ALONG)), List.of(), Stream.of(false, true).flatMap(way ->
                along(way).stream()).map(trace -> trace.name().contains(RAMP) || trace.name().equals(TURN) ? new Owned(
                        trace.whole(), road, new Given.Stated<>(RidgeRoad.WINDING)) : new Owned(trace.whole(), road))
                .toList());
    }
}
