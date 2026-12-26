package melons.innocent.core.driving.four;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import melons.innocent.core.driving.Open;
import melons.innocent.core.driving.Pushed;
import melons.innocent.core.driving.Told;
import org.junit.jupiter.api.Test;

/**
 * What a car's tyres give: turning and braking together never more than they hold at the loads they carry, the car
 * running wide and stopping later for it; never pulling across harder than would lift its inner wheels; and up a steep
 * hill, a car driven at the front pulling less than one driven at the back, its weight having gone back.
 */
class GripTest {

    @Test
    void turningAndBrakingTogetherStayWithinWhatTheTyresHold() {
        final Car car = new Car();
        final Drove drove = new Drove(car);
        final Tyres tyres = new Tyres(car, car.mass() * Drove.G / 4);
        final Gripped turning = drove.driven(new Open(), 25, new Told(0, 0, 1), 3).getLast().car();
        final double alone = drove.driven(turning, new Told(0, 0, 1), 1.0 / 120).getLast().why().across();
        final List<Drove.Ticked> ticks = drove.driven(turning, new Told(0, 1, 1), 1);
        Loads was = drove.driven(turning, new Told(0, 0, 1), 1.0 / 120).getLast().why().loads();
        boolean bound = false;
        for (final Drove.Ticked tick : ticks) {
            final Why.Worked why = tick.why();
            final double asked = car.mass() * Math.hypot(why.across(), why.ahead());
            assertTrue(asked <= tyres.front(was) + tyres.rear(was) + 1e-6, "more than the tyres hold");
            bound = bound || why.bound() == Bound.FRONT || why.bound() == Bound.REAR;
            was = why.loads();
        }
        final Why.Worked first = ticks.getFirst().why();
        System.out.println(String.format(Locale.ROOT, "90 km/h, all the steering: %.2f g across alone; braking full"
                + " as well: %.2f g across and %.2f g braking, held by its %s tyres", alone / Drove.G,
                first.across() / Drove.G, -first.ahead() / Drove.G, first.bound()));
        assertTrue(bound, "the tyres held it back");
        assertTrue(first.across() < 0.9 * alone, "it runs wide");
        assertTrue(-first.ahead() < 0.9 * car.stops(), "and stops later than its brakes would on a straight");
    }

    @Test
    void itNeverPullsAcrossHarderThanWouldLiftItsInnerWheels() {
        final Car tall = new Car(2_100, 1.2, 2.994, 1.5, 0.53, Wheels.REAR, 0.95, 0.12, 0.65, 9.5, 38_000, 42_000,
                70_000, 35_000, 0.6, 4.9, Math.toRadians(34), 2, 6, 0.15, 1.0);
        final List<Drove.Ticked> ticks = new Drove(tall).driven(new Open(), 20, new Told(0, 0, 1), 4);
        double most = 0;
        boolean over = false;
        for (final Drove.Ticked tick : ticks) {
            most = Math.max(most, tick.why().across());
            over = over || tick.why().bound() == Bound.OVERTURNING;
            assertTrue(tick.why().loads().least() >= 0, "a wheel pulled off the ground");
        }
        final Loads loads = ticks.getLast().why().loads();
        System.out.println(String.format(Locale.ROOT, "a car whose middle is 1.2 m up on a 1.5 m track: %.3f g across"
                + " at most, its limit %.3f; the inner wheels carry %.0f and %.0f N", most / Drove.G, tall.overturns(),
                loads.frontRight(), loads.rearRight()));
        assertTrue(over, "it came to its limit of turning over");
        assertEquals(tall.overturns(), most / Drove.G, 0.002);
        assertEquals(0, loads.frontRight() + loads.rearRight(), 0.002 * tall.mass() * Drove.G);
    }

    @Test
    void upASteepHillACarDrivenAtTheFrontPullsLessThanOneDrivenAtTheBack() {
        final double[] gathered = new double[Wheels.values().length];
        for (final Wheels wheels : Wheels.values()) {
            final Drove drove = new Drove(new Car().driving(wheels));
            final Gripped set = drove.set(new Hill(0.3, 0), 100, 3, new Pushed(0, 12, 0));
            final double after = drove.driven(set, new Told(1, 0, 0), 2).getLast().car().speed();
            gathered[wheels.ordinal()] = (after - 3) / 2;
            System.out.println(String.format(Locale.ROOT, "up a 30%% hill, driven %s: gathers %.2f m/s each second",
                    wheels, gathered[wheels.ordinal()]));
        }
        assertTrue(gathered[Wheels.FRONT.ordinal()] < gathered[Wheels.REAR.ordinal()]);
        assertTrue(gathered[Wheels.REAR.ordinal()] < gathered[Wheels.ALL.ordinal()]);
        assertTrue(gathered[Wheels.FRONT.ordinal()] > 0, "it climbs");
    }
}
