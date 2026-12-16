package melons.innocent.singapore.drive;

import com.example.fxsuite.avatar.sim.Controls;
import com.example.fxsuite.avatar.sim.Lift;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.avatar.sim.Place;
import melons.innocent.glm.testdrive.GlmChassis;
import melons.innocent.glm.testdrive.GlmDrive;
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

    private static final double STEP = 1 / 120.0;
    /** A road shorter than this is not driven; nor the first and the last of one, the car half off its end. */
    private static final double SHORT = 5_000;
    private static final double LAST = 600;
    private static final double KM = 100_000;
    /** How much of a road is driven by one car, at most. */
    private static final double PART = 4 * KM;
    private static final double KMH = 100 / 3.6;

    private final Roads roads = new Kept().roads();
    private final Underfoot underfoot = new Underfoot(roads);
    private final GlmChassis chassis = new GlmDrive(false).chassis();

    @Test
    void everyRoadOfItDrivenOnItsSurfaceAllTheWay() {
        final List<Guide.Leg> legs = roads.layout().lines().values().stream().filter(line -> line.road().length()
                > SHORT).flatMap(this::legs).toList();
        // the longest first, so that none is left to be waited for
        final List<Driven> runs = legs.stream().sorted(Comparator.comparingDouble(leg -> leg.from() - leg.to()))
                .toList().parallelStream().map(leg -> driven(leg, Math.min(90, ((CommonRoad) roads.layout().lines()
                        .get(leg.road()).road().road().asked()).speed()) * KMH)).toList();
        assertTrue(legs.stream().map(Guide.Leg::road).distinct().count() >= 145, legs.size() + " legs driven");
        assertTrue(legs.stream().mapToDouble(leg -> leg.to() - leg.from()).sum() > 400 * KM, "400 km of them");
        assertTrue(runs.stream().anyMatch(run -> run.highest() > 900) && runs.stream().anyMatch(run -> run.lowest()
                < -1_000), "over the highest of it and through the lowest");
        assertEquals("", runs.stream().filter(run -> !run.there() || run.off() > 250 || run.over() > 25)
                .map(Driven::toString).collect(Collectors.joining("\n")));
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
        final Driven run = driven(new Guide.Leg("AYE 2", 80_000, 200_000), 90 * KMH);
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

    /** How a run went: how far off its lane's middle it came, and off the surface, and where; how high and low. */
    private record Driven(Guide.Leg leg, boolean there, double along, double off, double offAt, double over,
                          double overAt, double highest, double lowest) {

        @Override
        public String toString() {
            return String.format("%s: %s, %.1f m off its lane at %.0f m, %.2f m off its surface at %.0f m",
                    leg.road(), there ? "driven" : "stopped at " + Math.round(along / 100) + " m", off / 100, offAt
                            / 100, over / 100, overAt / 100);
        }
    }

    private Driven driven(final Guide.Leg leg, final double speed) {
        final Guide guide = new Guide(roads, List.of(leg));
        final double[] start = guide.start();
        Lift car = new Lift(-1, chassis.chassis(), new Place(start[0], start[1], start[2] + chassis.ride(),
                start[3]), 0, 0, 0, true, true, 0, 0, 0, 0);
        final Underfoot under = new Underfoot(roads);
        Obstacles world = under.at(start[0], start[1]);
        double saidX = start[0];
        double saidZ = start[1];
        Driven run = new Driven(leg, false, 0, 0, 0, 0, 0, 0, 0);
        for (int step = 0; step < 120 * 900 && !guide.over(); step++) {
            final Place at = car.place();
            if (Math.hypot(at.x() - saidX, at.z() - saidZ) > 5_000) {
                saidX = at.x();
                saidZ = at.z();
                world = under.at(saidX, saidZ);
            }
            final double wheel = guide.wheel(at.x(), at.z(), at.yaw(), car.ahead());
            car = car.step(new Controls(car.ahead() < speed ? 1 : 0, wheel, 0, 0, true, false, 0, List.of()), STEP,
                    world, List.of());
            final double off = guide.off(car.place().x(), car.place().z());
            final double over = Math.abs(car.place().height() - chassis.ride() - roads.row(leg.road(), guide.along())
                    .up());
            run = new Driven(leg, guide.over(), guide.along(), Math.max(off, run.off()), off > run.off() ? guide.along()
                    : run.offAt(), Math.max(over, run.over()), over > run.over() ? guide.along() : run.overAt(),
                    Math.max(run.highest(), car.place().height()), Math.min(run.lowest(), car.place().height()
                            - chassis.ride()));
        }
        return run;
    }
}
