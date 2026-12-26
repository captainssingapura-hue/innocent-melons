package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.driving.Sampled;
import melons.innocent.core.driving.Told;
import melons.innocent.core.driving.balance.Met;
import melons.innocent.core.driving.four.Car;
import melons.innocent.core.driving.four.Grip;
import melons.innocent.core.driving.four.Gripped;
import melons.innocent.core.driving.four.Why;
import melons.innocent.core.step.Explained;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import org.junit.jupiter.api.Test;

/**
 * The GLM car driven the whole Ao-Tai road there and back with nobody at the keys, by a simple rule: it looks along
 * the road for how fast it may take what comes, and steers for the bend ahead and back toward its line. It stays on
 * the road, climbs to the top and comes down again, and its weight moves as the road and its driving ask.
 */
class CarOnTheRoadTest {

    private static final double G = 9.81;
    private static final double TOP = 25;
    private static final double ACROSS = 0.45 * G;
    private static final double SLOWS = 3.5;

    /** What the rule tells the car {@code now}, on {@code road}. */
    private Told told(final Gripped now, final Sampled road) {
        final double speed = now.speed();
        final double along = now.own().along();
        double wanted = TOP;
        for (double ahead = 0; ahead <= 150; ahead += 5) {
            final double bend = Math.abs(road.at(Math.min(road.length(), along + ahead)).bend());
            final double there = bend > 1e-6 ? Math.min(TOP, Math.sqrt(ACROSS / bend)) : TOP;
            wanted = Math.min(wanted, Math.sqrt(there * there + 2 * SLOWS * ahead));
        }
        final Lie soon = road.at(Math.min(road.length(), along + speed * 0.3));
        final double pull = speed * speed * soon.bend() - 1.2 * now.own().aside() - 2.0 * speed * Math.sin(now
                .own().off());
        final double most = now.most(pull >= 0);
        final double steer = most > 1e-6 ? Math.clamp(pull / most, -1, 1) : 0;
        final double gather = wanted - speed + G * Math.sin(Math.atan(now.lie().climb()));
        return new Told(Math.clamp(gather / 3, 0, 1), Math.clamp(-gather / 9.5, 0, 1), steer);
    }

    @Test
    void theCarIsDrivenTheWholeRoadThereAndBackOnItsPavementItsWeightMovingAsTheRoadAsks() {
        final CarRiding riding = new CarRiding(new Ridge().road());
        final Sampled road = riding.read().sampled();
        final Car car = riding.car().car();
        final Grip engine = new Grip(new Explaining(true));
        Gripped now = riding.first(0);
        Tick tick = new Tick(0, Ridable.RATE);
        final int most = (int) (3L * 3600 * Ridable.RATE);
        final CarTally tally = new CarTally(car, most);
        int met = 0;
        while (now.own().along() < road.length() - 1 && tick.count() < most) {
            final Explained<?, Gripped, Why> next = engine.simulated(now, tick, List.of(told(now, road)));
            now = next.state();
            met += (int) next.said().stream().filter(Met.class::isInstance).count();
            assertTrue(now.own().aside() <= now.lie().rightmost(car.reach()) + 1e-9 && now.own().aside()
                    >= now.lie().leftmost(car.reach()) - 1e-9, "off the road");
            tally.add(now, (Why.Worked) next.why());
            tick = tick.next();
        }
        System.out.println(tally.said(road.length(), tick.elapsed(), met));
        assertTrue(now.own().along() >= road.length() - 1, "driven to the end");
        assertTrue(tally.rose() > 300, "a climb and a descent");
        assertEquals(0, met, "kept off the edges by its driver");
        assertTrue(tally.moved()[0] > 0.02 && tally.moved()[1] > 0.02 && tally.moved()[2] > 0.05, "its weight moved");
    }
}
