package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.life.body.wear.Boots;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.Sampled;
import melons.innocent.core.driving.balance.Balance;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.driving.rider.Rider;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import melons.innocent.glm.rider.BikeRidden;
import melons.innocent.glm.rider.Seated;
import melons.innocent.glm.rider.Turnings;
import org.junit.jupiter.api.Test;

/**
 * The robot on board the motorcycle on the Ao-Tai road. The rider's own module turns the same front end as the ride
 * draws turning. Its hands stay on the grips and its feet on the pegs however far the bars are turned, and leaning the
 * motorcycle moves neither from where it holds or rests. And the whole road, ridden there and back by the rider with
 * the robot on board and its posture found at every frame as the bars turn, is ridden to its end, the robot never
 * further off the grips or the pegs than it may be, and finding its posture costs some microseconds a frame.
 */
class RiderAboardTest {

    private static final double WITHIN = 1.5;
    /** How many steps of the engine there are to a frame, at sixty frames a second. */
    private static final int FRAME = 2;

    private final BikeRidden bike = new BikeRidden();
    private final Turnings turnings = new Turnings(bike, new Seated(), 188, Boots.INSTANCE.under(), 5);

    @Test
    void theRidersModuleTurnsTheSameFrontEndAsTheRideDraws() {
        assertEquals(new Glm().steered(), bike.turning(), "the same parts turn with the bars");
    }

    @Test
    void itsHandsAndFeetKeepToTheGripsAndPegsAtEveryTurnOfTheBarsAndEveryLean() {
        for (final double bars : new double[] {-35, -20, -5, 0, 5, 20, 35}) {
            final List<Double> missed = turnings.missed(bars);
            assertTrue(missed.stream().allMatch(m -> m < WITHIN), bars + "°: " + missed);
            final Rig rig = turnings.rig(bars);
            double first = Double.NaN;
            for (final double lean : new double[] {-45, -30, -10, 0, 10, 30, 45}) {
                final Mat4 leaned = bike.leaned(lean);
                final Vec3 hand = bike.moved(leaned.times(turnings.seating().placed()), vec(rig.place(Part.RIGHT_HAND,
                        V3.ZERO)));
                final double off = hand.minus(bike.moved(leaned, bike.places(bars).rightGrip())).length();
                first = Double.isNaN(first) ? off : first;
                assertEquals(first, off, 1e-9, "leaning moves the hand with the grip");
            }
            System.out.printf(Locale.ROOT, "bars %5.1f°: hands off the grips %.2f and %.2f cm, feet off the pegs %.2f"
                    + " and %.2f cm, at every lean%n", bars, Math.max(missed.get(0), missed.get(1)), Math.max(missed
                            .get(2), missed.get(3)), missed.get(4), missed.get(5));
        }
    }

    @Test
    void theWholeRoadIsRiddenThereAndBackWithTheRobotOnBoardItsHandsOnTheGrips() {
        final Ridable ridge = new Ridge().road();
        final Stated.Read read = ridge.read();
        final Sampled road = read.sampled();
        final Rider rider = ridge.rider(read);
        final Balance engine = new Balance(new Explaining(false));
        Balanced now = new Balanced(ridge.bike(), road, 0, 0, new Geared(), new Facts());
        Balanced before = now;
        Tick tick = new Tick(0, Ridable.RATE);
        final List<Long> posed = new ArrayList<>();
        double worst = 0;
        double turned = 0;
        while (now.own().along() < road.length() - 1 && tick.count() < 4L * 3600 * Ridable.RATE) {
            before = now;
            now = engine.simulated(now, tick, List.of(rider.told(now))).state();
            if (tick.count() % FRAME == 0) {
                final double bars = new Blended(before, now).shown(0.5).bars();
                final long began = System.nanoTime();
                turnings.rig(bars);
                posed.add(System.nanoTime() - began);
                turned = Math.max(turned, Math.abs(bars));
                if (tick.count() % (FRAME * 300) == 0) {
                    worst = Math.max(worst, turnings.missed(bars).stream().mapToDouble(Double::doubleValue).max()
                            .orElseThrow());
                }
            }
            tick = tick.next();
        }
        final List<Long> sorted = posed.stream().sorted().toList();
        System.out.printf(Locale.ROOT, "%.1f km ridden with the robot on board in %.0f min; %,d frames posed, %.1f"
                + " microseconds at the middle, %.1f in 999 of 1,000, %.0f at worst; the bars turned %.1f degrees at"
                + " most; a reach missed by %.2f cm at worst%n", road.length() / 1000, tick.elapsed() / 60,
                posed.size(), sorted.get(sorted.size() / 2) / 1000.0, sorted.get(sorted.size() * 999 / 1000) / 1000.0,
                sorted.getLast() / 1000.0, turned, worst);
        assertTrue(now.own().along() >= road.length() - 1, "ridden to the end");
        assertTrue(worst < WITHIN, "on the grips and the pegs: " + worst);
    }

    private Vec3 vec(final V3 v) {
        return new Vec3(v.x(), v.y(), v.z());
    }
}
