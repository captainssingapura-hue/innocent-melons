package melons.innocent.beijing.drive;

import melons.innocent.driving.roads.Guide;
import melons.innocent.driving.roads.Trial;
import melons.innocent.driving.roads.Way;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.tiles.Roads;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The 2nd Ring driven right round by the engine's own car with nobody at the wheel, either way, past where it began and
 * on: in its lane and on its surface all the way; and each street that crosses it, over it or under.
 */
class LapTest {

    private static final double KM = 100_000;
    private static final double KMH = 100 / 3.6;
    private static final List<String> RING = List.of("2nd Ring 1", "2nd Ring 2");
    /** How much of it one car drives, and how far past where the next began. */
    private static final double PART = 4 * KM;
    private static final double ON = 0.3 * KM;
    private static final double LONG = 600;

    private final Roads roads = new Kept().roads();
    private final Trial trial = new Trial(roads);

    /** Each lap in parts, one car to each, the last of them going on over where the ring begins. */
    @Test
    void rightRoundAndOn() {
        final List<Trial.Run> runs = RING.stream().flatMap(road -> {
            final double length = line(road).road().length();
            final int parts = (int) Math.ceil(length / PART);
            return IntStream.range(0, parts).mapToObj(k -> k < parts - 1 ? List.of(new Guide.Leg(road, length * k
                    / parts, length * (k + 1) / parts + ON)) : over(road, length * k / parts));
        }).toList().parallelStream().map(legs -> trial.driven(legs, 80 * KMH, LONG)).toList();
        assertEquals("", wrong(runs));
        assertTrue(runs.stream().anyMatch(run -> run.highest() > 600) && runs.stream().anyMatch(run -> run.lowest()
                < -500), "over the highest of it and under the streets");
    }

    private List<Guide.Leg> over(final String road, final double from) {
        final List<Guide.Leg> legs = new Way(roads.layout()).along(List.of(road, road), from);
        return List.of(legs.getFirst(), new Guide.Leg(road, 0, ON));
    }

    /** Where it comes back to its beginning it is as high, and goes the same way. */
    @Test
    void asHighWhereItComesBack() {
        for (final String road : RING) {
            final Alignment line = line(road);
            assertTrue(line.road().road().finish() instanceof End.Round, road);
            final Pose start = line.at(0);
            final Pose end = line.end();
            assertEquals(0, Math.hypot(end.x() - start.x(), end.z() - start.z()), 2, road);
            assertEquals(start.up(), end.up(), 5, road);
            assertEquals(0, Math.IEEEremainder(end.heading() - start.heading(), 360), 0.05, road);
        }
    }

    /** Every street long enough for a car to go along it, at what it is made for or a town's speed. */
    @Test
    void everyStreetAcrossIt() {
        final List<Trial.Run> runs = roads.layout().lines().entrySet().stream().filter(line -> !RING.contains(line
                .getKey()) && line.getValue().road().length() > 0.1 * KM).toList().parallelStream().map(line ->
                trial.driven(List.of(new Guide.Leg(line.getKey(), 600, line.getValue().road().length() - 600)),
                        Math.min(50, ((CommonRoad) line.getValue().road().road().asked()).speed()) * KMH, LONG))
                .toList();
        assertTrue(runs.size() > 20, runs.size() + " streets");
        assertEquals("", wrong(runs));
    }

    private String wrong(final List<Trial.Run> runs) {
        return runs.stream().filter(run -> !run.there() || run.off() > 250 || run.over() > 25)
                .map(Trial.Run::toString).collect(Collectors.joining("\n"));
    }

    private Alignment line(final String road) {
        return roads.layout().lines().get(road);
    }
}
