package melons.innocent.core.driving.rider;

import java.util.ArrayList;
import java.util.List;
import melons.innocent.core.driving.Course;
import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.Pulling;
import melons.innocent.core.driving.balance.Balance;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.driving.balance.Bike;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;

/**
 * A road ridden by the rider from its start at rest to its end, at 120 ticks a second, no faster than so fast: every
 * state kept.
 *
 * @param course  the road
 * @param fastest no faster than this, in metres a second
 */
record Ride(Course course, double fastest) {

    static final int RATE = 120;

    List<Balanced> ridden() {
        final Bike bike = new Bike();
        final Pulling pulls = new Pulling();
        final Plan plan = new Plan(bike, course, 9.81, pulls, 0.92, fastest);
        final Rider rider = new Rider(plan, pulls, 9.81);
        final Balance engine = new Balance(new Explaining(false));
        Balanced now = new Balanced(bike, course, 0, 0, pulls, new Facts());
        Tick tick = new Tick(0, RATE);
        final List<Balanced> all = new ArrayList<>();
        while (now.own().along() < course.length() - 0.5 && tick.count() < 60L * 60 * RATE) {
            now = engine.simulated(now, tick, List.of(rider.told(now))).state();
            all.add(now);
            tick = tick.next();
        }
        return all;
    }
}
