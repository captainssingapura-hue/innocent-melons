package melons.innocent.core.driving.balance;

import java.util.ArrayList;
import java.util.List;
import melons.innocent.core.driving.Course;
import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.Going;
import melons.innocent.core.driving.Open;
import melons.innocent.core.driving.Pushed;
import melons.innocent.core.driving.Told;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;

/**
 * A motorcycle ridden on a road at so many ticks a second, told the same thing every tick, from a speed, its state
 * after each tick kept.
 *
 * @param rate how many ticks to a second
 * @param bike the motorcycle
 */
record Trial(int rate, Bike bike) {

    Trial(final int rate) {
        this(rate, new Bike());
    }

    /** Its states, a tick apart, ridden {@code seconds} from {@code speed} told {@code told}, pulled by nothing. */
    List<Balanced> ridden(final double speed, final Told told, final double seconds) {
        return ridden(new Open(), speed, told, seconds, new Pushed());
    }

    List<Balanced> ridden(final Course course, final double speed, final Told told, final double seconds,
                          final Drive drive) {
        final Balance engine = new Balance(new Explaining(true));
        final Balanced first = new Balanced(bike, course, course.length() / 2, 0, drive, new Facts());
        Balanced now = new Balanced(bike, course, new Going(first.going().at(), 0, speed * 100, 0), drive,
                new Facts(), first.own());
        final List<Balanced> states = new ArrayList<>();
        Tick tick = new Tick(0, rate);
        for (long k = 0; k < Math.round(seconds * rate); k++) {
            now = engine.simulated(now, tick, List.of(told)).state();
            states.add(now);
            tick = tick.next();
        }
        return states;
    }

    /** The state after the tick that ends {@code seconds} in. */
    Balanced at(final List<Balanced> states, final double seconds) {
        return states.get((int) Math.round(seconds * rate) - 1);
    }
}
