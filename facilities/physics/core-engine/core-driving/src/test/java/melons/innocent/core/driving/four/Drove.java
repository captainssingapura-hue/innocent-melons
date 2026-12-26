package melons.innocent.core.driving.four;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import melons.innocent.core.driving.Course;
import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.Going;
import melons.innocent.core.driving.Pushed;
import melons.innocent.core.driving.Told;
import melons.innocent.core.step.Explained;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;

/**
 * A car driven on a road at so many ticks a second, explaining, from a speed, its state and what was worked out
 * after each tick kept.
 *
 * @param rate how many ticks to a second
 * @param car  the car
 */
record Drove(int rate, Car car) {

    static final double G = 9.81;

    Drove(final Car car) {
        this(120, car);
    }

    /** What a tick gave: the car, and why. */
    record Ticked(Gripped car, Why.Worked why) {
    }

    /** Set down on {@code course} so far {@code along} its middle, going {@code speed} metres a second. */
    Gripped set(final Course course, final double along, final double speed, final Drive drive) {
        final Gripped first = new Gripped(car, course, along, 0, drive, new Facts());
        return new Gripped(car, course, new Going(first.going().at(), first.going().heading(), speed * 100, 0), drive,
                new Facts(), first.own());
    }

    /** Driven {@code seconds} from {@code first}, told {@code told} every tick. */
    List<Ticked> driven(final Gripped first, final Told told, final double seconds) {
        return driven(first, now -> told, seconds);
    }

    /** Driven {@code seconds} from {@code first}, told each tick what {@code telling} says of the car as it is. */
    List<Ticked> driven(final Gripped first, final Function<Gripped, Told> telling, final double seconds) {
        final Grip engine = new Grip(new Explaining(true));
        Gripped now = first;
        Tick tick = new Tick(0, rate);
        final List<Ticked> ticks = new ArrayList<>();
        for (long k = 0; k < Math.round(seconds * rate); k++) {
            final Explained<?, Gripped, Why> next = engine.simulated(now, tick, List.of(telling.apply(now)));
            now = next.state();
            ticks.add(new Ticked(now, (Why.Worked) next.why()));
            tick = tick.next();
        }
        return ticks;
    }

    /** Driven at {@code speed} on {@code course}, pulled by nothing, told {@code told}, for {@code seconds}. */
    List<Ticked> driven(final Course course, final double speed, final Told told, final double seconds) {
        return driven(set(course, course.length() / 2, speed, new Pushed()), told, seconds);
    }
}
