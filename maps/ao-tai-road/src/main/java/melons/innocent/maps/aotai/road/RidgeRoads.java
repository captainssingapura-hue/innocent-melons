package melons.innocent.maps.aotai.road;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Requirement;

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
    private static final String BOTH = "Both ways";
    /** How far round the middle of the road goes where both carriageways are one, in metres; the first goes wider. */
    private static final double TOGETHER = 63.8;
    private static final String TURN = "Where it turns back";
    private static final String WINDS = " winding up ";
    private static final String HAIRPIN = " hairpin ";

    /** Its ramps, from the west: down at the crest's km 9.9, and up at its 25.85 and its 34.6. */
    public List<Ramp> ramps() {
        return landings().stream().filter(Ramp.class::isInstance).map(Ramp.class::cast).toList();
    }

    /** Where it winds up the mountain's side, from the crest's 17.875 on and from its 30.4. */
    public List<Winding> windings() {
        return landings().stream().filter(Winding.class::isInstance).map(Winding.class::cast).toList();
    }

    /** What each stretch comes to, from the west: a ramp or a winding road, and last where it turns back. */
    public List<Landing> landings() {
        return List.of(new Ramp(-3_483.5, -3_297.3, 120, 3_350, 3_230, 7, 67, Optional.empty()),
                new WindingText().read("winding-2.txt"),
                new Ramp(10_308.3, -5_656.3, 95, 3_251, 3_333, 5, 60, 76),
                new WindingText().read("winding-4.txt"),
                new Ramp(16_978.1, -3_042.3, 48, 3_525, 3_624, 6, TOGETHER, Optional.empty()), turn());
    }

    /** Where it turns back, by the top of 拔仙台 and 11 m under that, which is left as it is. */
    public Turn turn() {
        return new Turn(19_577.3, -1_706.9, 36, 3_746, 60);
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
        return stretch(k, westbound).trace(k > 1 ? Optional.of((Joining) landings().get(k - 2)) : Optional.empty(),
                landings().get(k - 1));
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
            along.addAll(on(landings().get(k - 1), k, westbound));
        }
        return westbound ? along.reversed() : along;
    }

    /** The road from one stretch to the next; what both carriageways go along as one is told once, eastward. */
    private List<Trace> on(final Landing landing, final int k, final boolean westbound) {
        return switch (landing) {
            case Ramp ramp when !ramp.together() -> List.of(ramp.wound((westbound ? "Westbound" : "Eastbound") + RAMP
                    + k, westbound));
            case Ramp ramp -> westbound ? List.of() : List.of(ramp.wound(BOTH + RAMP + k, false));
            case Winding winding -> westbound ? List.of() : winding.traces(BOTH + WINDS + k);
            case Turn turn -> westbound ? List.of() : List.of(turn.turned(TURN));
        };
    }

    private Owned owned(final Trace trace, final Owned.Owner road) {
        final Given<Requirement> winding = new Given.Stated<>(trace.name().contains(HAIRPIN) ? RidgeRoad.HAIRPIN : trace
                .name().contains(WINDS) ? RidgeRoad.CLIMBING : RidgeRoad.WINDING);
        if (trace.name().startsWith(BOTH)) {
            return new Owned(trace.whole().shared(new RidgeStandard().shared()), road, winding, new Given.Stated<>(
                    new RidgeStandard().bothWaysDressed()));
        }
        return trace.name().contains(RAMP) || trace.name().equals(TURN) ? new Owned(trace.whole(), road, winding)
                : new Owned(trace.whole(), road);
    }

    /**
     * All of it, a section to each stretch along the mountain, and to each way round a ramp and where it turns back,
     * which are of the class that winds: another begins only where something else is asked of the road.
     */
    public RoadMap map() {
        final Owned.Owner road = new Owned.Owner.OfRoad(NAME);
        return new RoadMap(List.of(new Road(NAME, RidgeRoad.ALONG)), List.of(), Stream.of(false, true).flatMap(way ->
                along(way).stream()).map(trace -> owned(trace, road)).toList());
    }
}
