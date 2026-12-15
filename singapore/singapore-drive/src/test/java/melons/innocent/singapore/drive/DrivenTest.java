package melons.innocent.singapore.drive;

import com.example.fxsuite.avatar.sim.Controls;
import com.example.fxsuite.avatar.sim.Lift;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.avatar.sim.Place;
import melons.innocent.glm.testdrive.GlmChassis;
import melons.innocent.glm.testdrive.GlmDrive;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Row;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The interchange driven by the engine's own car with nobody at the wheel: every road of it, as far as it is near,
 * at the speed it is made for or a town's, the car on its surface all the way, over what it passes over and under what
 * passes over it.
 */
class DrivenTest {

    private static final double STEP = 1 / 120.0;
    private static final double NEAR = 120_000;
    private static final double KMH = 100 / 3.6;

    private final Roads roads = new Interchange().roads();
    private final Underfoot underfoot = new Underfoot(roads);
    private final GlmChassis chassis = new GlmDrive(false).chassis();

    @Test
    void everyRoadOfItDrivenOnItsSurfaceAllTheWay() {
        final List<String> wrong = new ArrayList<>();
        int driven = 0;
        double highest = 0;
        for (final Alignment line : roads.layout().lines().values()) {
            final String road = line.road().road().name();
            final Guide.Leg leg = near(line);
            if (leg == null) {
                continue;
            }
            driven++;
            final Driven run = driven(leg, Math.min(80, ((CommonRoad) line.road().road().asked())
                    .speed()) * KMH);
            highest = Math.max(highest, run.highest());
            if (run.off() > 250 || run.over() > 12) {
                wrong.add(String.format("%s: %.1f m off its lane at %.0f m, %.2f m off its surface at %.0f m", road,
                        run.off() / 100, run.offAt() / 100, run.over() / 100, run.overAt() / 100));
            }
        }
        assertTrue(driven >= 20, driven + " roads driven");
        assertTrue(highest > 900, "the highest of it driven over: " + highest);
        assertEquals(List.of(), wrong);
    }

    @Test
    void throughTheTunnelsAndUnderWhatIsOverThem() {
        for (final Guide.Leg leg : List.of(new Guide.Leg("CTE 1", 980_000, 1_430_000), new Guide.Leg("CTE 2", 170_000,
                620_000), new Guide.Leg("AYE 2", 80_000, 200_000))) {
            final Driven run = driven(leg, 90 * KMH);
            assertTrue(run.lowest() < -700, leg.road() + " no lower than " + run.lowest());
            assertTrue(run.off() < 250 && run.over() < 15, leg.road() + ": " + run);
        }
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

    /** The part of a road that is near the interchange's middle. */
    private Guide.Leg near(final Alignment line) {
        double from = Double.NaN;
        double to = Double.NaN;
        for (double s = 0; s <= line.road().length(); s += 1_000) {
            final Pose at = line.at(s);
            if (Math.hypot(at.x() - Interchange.X, at.z() - Interchange.Z) < NEAR) {
                from = Double.isNaN(from) ? s : from;
                to = s;
            }
        }
        return to - from > 5_000 ? new Guide.Leg(line.road().road().name(), from, to) : null;
    }

    /** How a run went: how far off its lane's middle it came, and off the surface, and where; how high and low. */
    private record Driven(double off, double offAt, double over, double overAt, double highest, double lowest) {
    }

    private Driven driven(final Guide.Leg leg, final double speed) {
        final Guide guide = new Guide(roads, List.of(leg));
        final double[] start = guide.start();
        Lift car = new Lift(-1, chassis.chassis(), new Place(start[0], start[1], start[2] + chassis.ride(),
                start[3]), 0, 0, 0, true, true, 0, 0, 0, 0);
        Obstacles world = underfoot.at(start[0], start[1]);
        double saidX = start[0];
        double saidZ = start[1];
        Driven run = new Driven(0, 0, 0, 0, 0, 0);
        for (int step = 0; step < 120 * 400 && !guide.over(); step++) {
            final Place at = car.place();
            if (Math.hypot(at.x() - saidX, at.z() - saidZ) > 5_000) {
                saidX = at.x();
                saidZ = at.z();
                world = underfoot.at(saidX, saidZ);
            }
            final double wheel = guide.wheel(at.x(), at.z(), at.yaw(), car.ahead());
            car = car.step(new Controls(car.ahead() < speed ? 1 : 0, wheel, 0, 0, true, false, 0, List.of()), STEP,
                    world, List.of());
            final double off = guide.off(car.place().x(), car.place().z());
            final double over = Math.abs(car.place().height() - chassis.ride() - roads.row(leg.road(), guide.along())
                    .up());
            run = new Driven(Math.max(off, run.off()), off > run.off() ? guide.along() : run.offAt(), Math.max(over,
                    run.over()), over > run.over() ? guide.along() : run.overAt(), Math.max(run.highest(),
                            car.place().height()), Math.min(run.lowest(), car.place().height() - chassis.ride()));
        }
        assertTrue(guide.over(), leg.road() + " not got to the end of: at " + guide.along() + " of " + leg);
        return run;
    }
}
