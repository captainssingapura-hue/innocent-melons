package melons.innocent.road.spec;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Grade;

import java.time.Year;
import java.util.List;
import java.util.Optional;

/** The road design paper's examples, each as a specification. In centimetres. */
record Examples() {

    /** Nobody's roads in particular, keeping left. */
    Governed anyone() {
        return new Governed(new Authority("anyone", Optional.empty(), Side.LEFT), Year.of(2026));
    }

    /** Two lanes, keeping left, a shoulder beside each, the line between them. */
    Strips twoWay() {
        return new Strips(List.of(new Strip.Shoulder("left shoulder"), new Strip.Lane("out", Strip.Way.WITH),
                new Strip.Lane("back", Strip.Way.AGAINST), new Strip.Shoulder("right shoulder")), 2);
    }

    /** Them laid: shoulders 1 m, lanes 3.5 m. */
    List<Laid> nineMetres() {
        return List.of(new Laid(100), new Laid(350), new Laid(350), new Laid(100));
    }

    /** Over the river on a level middle, up to it at 3% and down from it: 700 m. */
    Road ferryRoad(final Given<Carrier> bridge) {
        final Section up = new Section(25_000, nineMetres()).rising(new Grade(3)).within(new Limits(
                new Given.Stated<>(600.0), new Given.Stated<>(800.0), new Given.Derived<>()));
        final Section level = up.then(20_000).rising(new Grade(0));
        final Section down = up.then(25_000).rising(new Grade(-3));
        return new Road("ferry road", new Asked(60), new Given.Derived<>(), new Given.Stated<>(530.0), twoWay(),
                new End.Placed(new Pose(0, 0, 400, 90)),
                new End.Free(), List.of(up, level, down),
                List.of(new Crossing("the river", 35_000, 60, 4_000, 100, 600, bridge)), List.of());
    }

    /** A lane 9 m wide up from a junction's mouth, climbing away. */
    Road millLane(final String junction, final String mouth) {
        return new Road("mill lane", new Asked(40), new Given.Derived<>(), new Given.Derived<>(), twoWay(),
                new End.Gate(junction, mouth), new End.Free(),
                List.of(new Section(20_000, nineMetres()).rising(new Grade(5))), List.of(), List.of());
    }

    /** The road on from the ferry's, level. */
    Road quayRoad() {
        return new Road("quay road", new Asked(60), new Given.Derived<>(), new Given.Derived<>(), twoWay(),
                new End.Gate("ferry cross", "quay"), new End.Free(), List.of(new Section(20_000, nineMetres())),
                List.of(), List.of());
    }

    /** The ferry road and the quay's on from it, and a lane, meeting. */
    Network ferryCross(final Junction junction, final Road lane) {
        final Road ferry = ferryRoad(new Given.Derived<>());
        return new Network(anyone(), List.of(new Road(ferry.name(), ferry.asked(), ferry.governed(), ferry.headroom(),
                ferry.strips(), ferry.start(), new End.Gate("ferry cross", "ferry"), ferry.sections(),
                ferry.crossings(), ferry.carried()), quayRoad(), lane), List.of(junction), List.of(), List.of());
    }

    /** A T, where the ferry road ends: the mill lane gives way. */
    Junction tee() {
        return new Junction("ferry cross", 71_500, 0, 400, List.of(new Arm(new Mouth("mill lane", 500, 1_500, 20)),
                new Arm(new Mouth("quay", 1_500, 0, 90)), new Arm(new Mouth("ferry", -1_500, 0, 270))));
    }

    /** The test drive's track: up 6% to 11 m, level 120 m, and down a spiral a turn and a half, 18 m round. */
    Road track() {
        final Strips oneWay = new Strips(List.of(new Strip.Shoulder("left"), new Strip.Lane("one", Strip.Way.WITH),
                new Strip.Lane("two", Strip.Way.WITH), new Strip.Shoulder("right")), 2);
        final double round = 2 * Math.PI * 1_800 * 1.5;
        final Section up = new Section(1_100 / 0.06, nineMetres()).rising(new Grade(6));
        final Section down = up.then(round).rising(new Grade(-100 * 1_100 / round))
                .bending(new Bend.Curve(1_800, Side.RIGHT));
        return new Road("the track", new Asked(30), new Given.Derived<>(), new Given.Derived<>(), oneWay,
                new End.Placed(new Pose(0, 0, 0, 0)),
                new End.Free(), List.of(up, up.then(12_000).rising(new Grade(0)), down), List.of(), List.of());
    }

    /** A strip laid 3.5 m wide, falling 2.5% to the right. */
    Laid falling() {
        return new Laid(350, new Given.Stated<>(new Crossfall(2.5)), new Given.Derived<>());
    }
}
