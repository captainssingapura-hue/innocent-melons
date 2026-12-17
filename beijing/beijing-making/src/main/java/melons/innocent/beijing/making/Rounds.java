package melons.innocent.beijing.making;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.mapping.Carriageways;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.survey.RoundOver;
import melons.innocent.road.tracing.Trace;
import melons.innocent.road.tracing.Traced;
import melons.innocent.road.tracing.Tracer;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * The 2nd Ring's interchanges that are roundabouts over it, as photographs and maps have them: how large each is, and
 * which roads come to it where. In metres on the map.
 */
record Rounds() implements StatelessFunctionalObject {

    private static final double METRE = 100;
    /** The way out of the city from Chaoyangmen, that no road was made of. */
    static final String CHAOYANGMEN_OUT = "朝阳门外大街 2";

    /** Chaoyangmen: the avenue from either side, and a slip road to or from the ring in each corner. */
    Rounded chaoyangmen() {
        final CommonRoad.Street street = new CommonRoad.Street(CommonRoad.Role.ARTERIAL, CommonRoad.Street.Speed
                .KMH_30);
        final Carriageways across = new Carriageways(Rings.BEIJING.keeps(), street);
        final RoundOver over = new RoundOver("朝阳门桥", new Pose(3_268 * METRE, 2_115 * METRE, 1.2 * METRE, -1),
                50 * METRE, 61 * METRE, 28 * METRE, 4.5 * METRE, new RoundOver.Deck(street, across
                .strips(4), across.laid(4, 4)), Rings.BEIJING.keeps());
        return new Rounded(over, List.of(
                new Rounded.Come(Side.LEFT, "avenue", "朝阳门内大街 2", true, 3_188, 2_109),
                new Rounded.Come(Side.LEFT, "avenue", "朝阳门内大街 1", false, 3_188, 2_118),
                new Rounded.Come(Side.LEFT, "slip in", "slip 88", true, 3_236, 2_182),
                new Rounded.Come(Side.LEFT, "slip out", "slip 97", false, 3_240, 2_048),
                new Rounded.Come(Side.RIGHT, "avenue", "朝阳门外大街 1", true, 3_352, 2_123),
                new Rounded.Come(Side.RIGHT, "avenue", CHAOYANGMEN_OUT, false, 3_352, 2_116),
                new Rounded.Come(Side.RIGHT, "slip in", "slip 68", true, 3_310, 2_046),
                new Rounded.Come(Side.RIGHT, "slip out", "slip 74", false, 3_298, 2_182)),
                List.of("朝阳门桥 1"), List.of("2nd Ring 1", "2nd Ring 2", "slip 15", "slip 17"),
                List.of(new Rounded.Leave("slip 17", "slip 88", 0),
                        new Rounded.Leave("德胜门西大街 1", "slip 15", -50)),
                // as at Dongsishitiao: 4 m over the ring, 3 m over the side roads
                Map.of("2nd Ring 1", 4.0, "2nd Ring 2", 4.0, "slip 15", 3.0, "slip 17", 3.0));
    }

    /** The roads no map road was made of, as far as they are wanted. */
    List<Road> missing() {
        final CommonRoad.Street street = new CommonRoad.Street(CommonRoad.Role.ARTERIAL, CommonRoad.Street.Speed
                .KMH_50);
        final Carriageways across = new Carriageways(Rings.BEIJING.keeps(), street);
        final Traced line = new Tracer((one, other) -> one == other ? 0 : 1_000, METRE).traced(places(3_340, 2_112,
                3_368, 2_120, 3_424, 2_122, 3_479, 2_121, 3_538, 2_113));
        return List.of(new Road(CHAOYANGMEN_OUT, street, new Given.Derived<>(), new Given.Derived<>(), across.strips(3),
                new End.Placed(line.start()), new End.Free(), line.pieces().stream().map(piece -> new Section(piece
                        .length(), across.laid(3, 3)).bending(piece.bend())).toList(), List.of(), List.of()));
    }

    private Trace places(final double... along) {
        return new Trace(Stream.iterate(0, k -> k < along.length, k -> k + 2).map(k -> new Trace.Place(along[k] * METRE,
                along[k + 1] * METRE)).toList());
    }
}
