package melons.innocent.core.driving.four;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import melons.innocent.core.driving.Open;
import melons.innocent.core.driving.Pushed;
import melons.innocent.core.driving.Steering;
import melons.innocent.core.driving.Told;
import org.junit.jupiter.api.Test;

/**
 * A car steered by two keys as the motorcycle is ({@link Steering}, with a car's figures): a key held is a bend that
 * pulls across what the key asks at that speed, gentler the faster; at a crawl it turns as its wheels point.
 */
class SteeredCarTest {

    /** Its states with the right key held from {@code speed} for {@code seconds}. */
    private List<Drove.Ticked> keyed(final double speed, final double seconds) {
        final Car car = new Car();
        final Steering steering = car.steering();
        final double[] turned = {0};
        final Drove drove = new Drove(car);
        return drove.driven(drove.set(new Open(), 0, speed, new Pushed()), now -> {
            turned[0] = steering.turned(turned[0], false, true, now.speed(), 1.0 / drove.rate());
            return new Told(0, 0, steering.across(turned[0], now.speed(), now.most(true) / now.pull(),
                    now.most(false) / now.pull()));
        }, seconds);
    }

    @Test
    void aKeyHeldIsABendThatPullsWhatTheKeyAsks() {
        final Steering steering = new Car().steering();
        for (final double speed : new double[] {12, 20, 28, 40}) {
            final Drove.Ticked settled = keyed(speed, 6).getLast();
            final double pulls = settled.why().across() / Drove.G;
            System.out.println(String.format(Locale.ROOT, "%4.0f km/h, a key held: pulls %.2f g across (asked %.2f),"
                    + " a bend of %4.0f m, rolled %.1f degrees", speed * 3.6, pulls, steering.asks(speed),
                    settled.car().speed() / settled.car().own().yaw(), Math.toDegrees(settled.why().roll())));
            assertEquals(steering.asks(speed), pulls, 0.02, "the bend pulls what the key asks");
            assertEquals(Bound.NOTHING, settled.why().bound(), "short of all it may");
        }
    }

    @Test
    void atACrawlItTurnsAsItsWheelsPoint() {
        final Car car = new Car();
        final Drove.Ticked crawl = new Drove(car).driven(new Open(), 1, new Told(0, 0, 1), 3).getLast();
        final double expected = crawl.car().speed() * Math.tan(car.lock()) / car.wheelbase();
        System.out.println(String.format(Locale.ROOT, "at 3.6 km/h on full lock: turns %.3f a second, a circle of"
                + " %.1f m", crawl.car().own().yaw(), crawl.car().speed() / crawl.car().own().yaw()));
        assertEquals(expected, crawl.car().own().yaw(), 1e-3);
        assertTrue(new Car().steering().asks(40) < new Car().steering().asks(10));
    }
}
