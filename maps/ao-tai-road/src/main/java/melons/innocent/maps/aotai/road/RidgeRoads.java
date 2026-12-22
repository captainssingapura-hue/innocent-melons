package melons.innocent.maps.aotai.road;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Intersection;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.dressing.Dressing;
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
    private static final String TURN = "Where it turns back";
    private static final String WINDS = " winding up ";
    private static final String DOWN = " winding down ";
    private static final String HAIRPIN = " hairpin ";
    private static final String ON = ", on";
    private static final String OFF = ", off";

    /** Its ramps: none is left, for the road winds up and down the mountain's side instead. */
    public List<Ramp> ramps() {
        return landings().stream().filter(Ramp.class::isInstance).map(Ramp.class::cast).toList();
    }

    /** Where it winds down the mountain's side to the crest's km 9.9, and up it from its 17.875, 25.85, 30.4, 34.6. */
    public List<Winding> windings() {
        return landings().stream().filter(Winding.class::isInstance).map(Winding.class::cast).toList();
    }

    /** What each stretch comes to, from the west: a ramp or a winding road, and last where it turns back. */
    public List<Landing> landings() {
        return List.of(new WindingText().read("winding-1.txt"),
                new WindingText().read("winding-2.txt"),
                new WindingText().read("winding-3.txt"),
                new WindingText().read("winding-4.txt"),
                new WindingText().read("winding-5.txt"), turn());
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
            case Winding winding -> westbound ? List.of() : winding.traces(BOTH + (winding.to().up() > winding.from()
                    .up() ? WINDS : DOWN) + k);
            case Turn turn -> westbound ? List.of() : List.of(turn.turned(TURN));
        };
    }

    private Owned owned(final PlainSection whole, final Owned.Owner road) {
        final String name = whole.name();
        final Given<Requirement> winding = new Given.Stated<>(name.contains(HAIRPIN) ? RidgeRoad.HAIRPIN : name
                .contains(WINDS) || name.contains(DOWN) ? RidgeRoad.CLIMBING : RidgeRoad.WINDING);
        if (name.startsWith(BOTH)) {
            return new Owned(whole.shared(new RidgeStandard().shared()), road, winding, new Given.Stated<>(
                    new RidgeStandard().bothWaysDressed()));
        }
        return name.contains(RAMP) || name.equals(TURN) ? new Owned(whole, road, winding) : new Owned(whole, road);
    }

    /** The roads to the lakes off it, each by a junction of its own: to 大爷海, off the fifth winding road. */
    public List<SideRoad> sideRoads() {
        return List.of(new SideRoadText().read("dayehai-road.txt", "大爷海 Road", "大爷海 junction"));
    }

    /** The first leg of the winding road {@code side} leaves, as it is drawn. */
    public Trace leg(final SideRoad side) {
        final Winding winding = windings().get(side.winding() - 1);
        return winding.traces(BOTH + (winding.to().up() > winding.from().up() ? WINDS : DOWN) + side.winding())
                .getFirst();
    }

    /** A piece of it as a section, or two where a road to a lake leaves it between. */
    private List<Owned> cut(final Trace trace, final Owned.Owner road) {
        for (final SideRoad side : sideRoads()) {
            if (trace.name().equals(leg(side).name())) {
                final Slips slips = side.slips(trace);
                final Owned.Owner junction = new Owned.Owner.OfIntersection(side.junction());
                final Given<Requirement> climbs = new Given.Stated<>(RidgeRoad.CLIMBING);
                final Given<Dressing> dressed = new Given.Stated<>(new RidgeStandard().bothWaysDressed());
                return List.of(owned(slips.before(trace.name()), road), new Owned(slips.joining(side.junction()
                        + ON), junction, climbs, dressed), owned(slips.between(trace.name() + ", by " + side
                                .junction()), road), new Owned(slips.leaving(side.junction() + OFF), junction, climbs,
                                        dressed));
            }
        }
        return List.of(owned(trace.whole(), road));
    }

    /** A road to a lake and the slips it leaves by and comes back by, as sections. */
    private List<Owned> side(final SideRoad side) {
        final Slips slips = side.slips(leg(side));
        final End from = side.from(leg(side));
        final RidgeStandard standard = new RidgeStandard();
        // the slips are the road to the lake's, as the carriageways are the ridge road's, its two ways parted
        final Owned.Owner its = new Owned.Owner.OfRoad(side.name());
        final Given<Requirement> slow = new Given.Stated<>(RidgeRoad.SLIP);
        return List.of(new Owned(slips.slipOff(side.junction() + ", slip off").whole(), its, slow), new Owned(slips
                .slipOn(side.junction() + ", slip on", from).whole(), its, slow), new Owned(side.trace(from)
                        .whole().shared(standard.sideShared()), new Owned.Owner.OfRoad(side.name()), new Given.Stated<>(
                                RidgeRoad.CLIMBING), new Given.Stated<>(standard.bothWaysDressed())));
    }

    /**
     * All of it, a section to each stretch along the mountain, and to each way round a ramp and where it turns back,
     * which are of the class that winds: another begins only where something else is asked of the road. And the roads
     * to the lakes, a road of their own each, with the junction each leaves it by.
     */
    public RoadMap map() {
        final Owned.Owner road = new Owned.Owner.OfRoad(NAME);
        final List<Road> roads = new ArrayList<>(List.of(new Road(NAME, RidgeRoad.ALONG)));
        final List<Intersection> meet = new ArrayList<>();
        final List<Owned> sections = new ArrayList<>(Stream.of(false, true).flatMap(way -> along(way).stream())
                .flatMap(trace -> cut(trace, road).stream()).toList());
        for (final SideRoad side : sideRoads()) {
            roads.add(new Road(side.name(), RidgeRoad.CLIMBING));
            meet.add(new Intersection(side.junction(), List.of(NAME, side.name()), RidgeRoad.SLIP));
            sections.addAll(side(side));
        }
        return new RoadMap(roads, meet, sections);
    }
}
