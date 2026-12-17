package melons.innocent.singapore.drive;

import com.example.fxsuite.avatar.sim.Obstacles;
import melons.innocent.driving.roads.Guide;
import melons.innocent.driving.roads.Trial;
import melons.innocent.driving.roads.Underfoot;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Row;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The expressways driven by the engine's own car with nobody at the wheel: every carriageway and slip road from end to
 * end, at the speed it is made for or a town's, the car on its surface all the way, over what it passes over and
 * under what passes over it.
 */
class DrivenTest {

    /** A road shorter than this is not driven; nor the first and the last of one, the car half off its end. */
    private static final double SHORT = 5_000;
    private static final double LAST = 600;
    private static final double KM = 100_000;
    /** How much of a road is driven by one car, at most. */
    private static final double PART = 4 * KM;
    private static final double KMH = 100 / 3.6;
    /** How long a run may take, in seconds. */
    private static final double LONG = 900;

    private final Roads roads = new Kept().roads();
    private final Underfoot underfoot = new Underfoot(roads);
    private final Trial trial = new Trial(roads);

    @Test
    void everyRoadOfItDrivenOnItsSurfaceAllTheWay() {
        final List<Guide.Leg> legs = roads.layout().lines().values().stream().filter(line -> line.road().length()
                > SHORT).flatMap(this::legs).toList();
        // the longest first, so that none is left to be waited for
        final List<Trial.Run> runs = legs.stream().sorted(Comparator.comparingDouble(leg -> leg.from() - leg.to()))
                .toList().parallelStream().map(leg -> trial.driven(List.of(leg), Math.min(90, ((CommonRoad) roads
                        .layout().lines().get(leg.road()).road().road().asked()).speed()) * KMH, LONG)).toList();
        assertTrue(legs.stream().map(Guide.Leg::road).distinct().count() >= 145, legs.size() + " legs driven");
        assertTrue(legs.stream().mapToDouble(leg -> leg.to() - leg.from()).sum() > 400 * KM, "400 km of them");
        assertTrue(runs.stream().anyMatch(run -> run.highest() > 900) && runs.stream().anyMatch(run -> run.lowest()
                < -1_000), "over the highest of it and through the lowest");
        assertEquals("", runs.stream().filter(run -> !run.there() || run.off() > 250 || run.over() > 25)
                .map(Trial.Run::toString).collect(Collectors.joining("\n")));
    }

    /** A road parted into lengths that are each driven by a car of its own, each going on a little into the next. */
    private Stream<Guide.Leg> legs(final Alignment line) {
        final double length = line.road().length();
        final int parts = (int) Math.ceil(length / PART);
        return IntStream.range(0, parts).mapToObj(k -> new Guide.Leg(line.road().road().name(), Math.max(LAST, length
                * k / parts), Math.min(length - LAST, length * (k + 1) / parts + LAST)));
    }

    @Test
    void underWhatIsOverTheAyerRajah() {
        final Trial.Run run = trial.driven(List.of(new Guide.Leg("AYE 2", 80_000, 200_000)), 90 * KMH, LONG);
        assertTrue(run.there() && run.lowest() < -600 && run.off() < 250 && run.over() < 15, run.toString());
    }

    /** The ground over a tunnel is driven over as any ground is; and where a road is in a trench, it is open. */
    @Test
    void theGroundOverThemStillThere() {
        final Row under = roads.row("CTE 1", 1_250_000);
        final double x = under.x(-700);
        final double z = under.z(-700);
        final Obstacles world = underfoot.at(x, z);
        assertEquals(0, world.footing(x, z, 20, 60).height(), 1);
        assertEquals(under.up(), world.footing(x, z, 20, under.up() + 60).height(), 5);
        final Row open = roads.row("CTE 1", 1_025_000);
        assertEquals(open.up(), underfoot.at(open.x(-700), open.z(-700)).footing(open.x(-700), open.z(-700), 20, 60)
                .height(), 5);
    }
}
