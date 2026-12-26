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
 * What each of a car's four wheels carries, worked out from the forces on it and never said: the four together are
 * what presses it on the road; a bend, braking, speeding, a hill, a road falling across and a crest each move it as
 * the car's geometry says.
 */
class LoadsTest {

    private final Car car = new Car();
    private final Drove drove = new Drove(car);
    private final double weight = car.mass() * Drove.G;

    private Why.Worked last(final List<Drove.Ticked> ticks) {
        return ticks.getLast().why();
    }

    @Test
    void theFourLoadsAddUpToItsWeightOnTheLevelAndToItsWeightTimesTheCosinesOnASlope() {
        assertEquals(weight, last(drove.driven(new Open(), 0, new Told(), 1)).loads().sum(), 1e-6);
        for (final double[] hill : new double[][] {{0.2, 0}, {-0.2, 0}, {0, 0.1}, {0.15, -0.08}}) {
            final Loads loads = last(drove.driven(new Hill(hill[0], hill[1]), 0, new Told(), 1)).loads();
            final double expected = weight * Math.cos(Math.atan(hill[0])) * Math.cos(Math.atan(hill[1]));
            System.out.println(String.format(Locale.ROOT, "standing, climb %5.2f, tilt %5.2f: %8.1f N against %8.1f",
                    hill[0], hill[1], loads.sum(), expected));
            assertEquals(expected, loads.sum(), 1e-6);
        }
    }

    @Test
    void aSteadyBendMovesWeightToTheOuterWheelsByItsPullTimesItsHeightOverItsTrack() {
        final Why.Worked why = last(drove.driven(new Open(), 20, new Told(0, 0, 0.5), 6));
        final Loads loads = why.loads();
        final double moved = car.mass() * why.across() * car.high() / car.track();
        final double share = car.rollFront() / car.roll();
        System.out.println(String.format(Locale.ROOT, "72 km/h, steered half: %.2f g across; outer %.0f + %.0f N, inner"
                + " %.0f + %.0f N; moved %.0f N, %.2f of it at the front", why.across() / Drove.G, loads.frontLeft(),
                loads.rearLeft(), loads.frontRight(), loads.rearRight(), moved, share));
        assertTrue(why.across() > 0.3 * Drove.G, "it turns");
        assertEquals(moved, (loads.left() - loads.right()) / 2, 1e-6 * weight);
        assertEquals(moved * share, (loads.frontLeft() - loads.frontRight()) / 2, 1e-6 * weight);
        assertEquals(weight, loads.sum(), 1e-6);
    }

    @Test
    void brakingAndSpeedingMoveWeightForeAndAftByTheForceTimesItsHeightOverItsWheelbase() {
        final Why.Worked braked = last(drove.driven(new Open(), 25, new Told(0, 0.5, 0), 1));
        final double still = weight * car.front();
        final double dives = -car.mass() * braked.ahead() * car.high() / car.wheelbase();
        System.out.println(String.format(Locale.ROOT, "braking half at %.2f g: front %.0f N, %.0f more than standing",
                -braked.ahead() / Drove.G, braked.loads().front(), braked.loads().front() - still));
        assertEquals(-0.5 * car.stops(), braked.ahead(), 1e-6, "braking half, as hard as half its brakes");
        assertEquals(still + dives, braked.loads().front(), 1e-6 * weight);
        final Why.Worked sped = last(drove.driven(drove.set(new Open(), 500, 10, new Pushed(0, 3, 0)), new Told(1, 0,
                0), 1));
        System.out.println(String.format(Locale.ROOT, "speeding at %.2f g: back %.0f N, %.0f more than standing",
                sped.ahead() / Drove.G, sped.loads().rear(), sped.loads().rear() - weight * (1 - car.front())));
        assertEquals(3, sped.ahead(), 1e-6);
        assertEquals(weight * (1 - car.front()) + car.mass() * 3 * car.high() / car.wheelbase(), sped.loads().rear(),
                1e-6 * weight);
    }

    @Test
    void aHillMovesWeightToTheDownhillAxleAndARoadFallingAcrossToTheLowSide() {
        for (final double climb : new double[] {0.15, -0.15}) {
            final Loads loads = last(drove.driven(new Hill(climb, 0), 0, new Told(0, 1, 0), 1)).loads();
            final double angle = Math.atan(climb);
            final double moved = weight * Math.sin(angle) * car.high() / car.wheelbase();
            System.out.println(String.format(Locale.ROOT, "braked on a climb of %5.2f: front %.0f N, back %.0f N",
                    climb, loads.front(), loads.rear()));
            assertEquals(weight * Math.cos(angle) * (1 - car.front()) + moved, loads.rear(), 1e-6 * weight);
        }
        final Loads tilted = last(drove.driven(new Hill(0, 0.1), 0, new Told(), 1)).loads();
        final double down = weight * Math.sin(Math.atan(0.1)) * car.high() / car.track();
        System.out.println(String.format(Locale.ROOT, "standing on a road falling 0.1 to the right: left %.0f N,"
                + " right %.0f N", tilted.left(), tilted.right()));
        assertEquals(2 * down, tilted.right() - tilted.left(), 1e-6 * weight);
    }

    @Test
    void aCrestLightensItAndADipPressesItByItsSpeedSquaredOverTheRadius() {
        for (final double radius : new double[] {200, -200}) {
            final Gripped set = drove.set(new Crested(radius), 500, 20, new Pushed());
            final Loads loads = drove.driven(set, new Told(), 1.0 / 120).getLast().why().loads();
            final double expected = car.mass() * (Drove.G - 20 * 20 / radius);
            System.out.println(String.format(Locale.ROOT, "72 km/h over a %s of %.0f m: %.0f N, standing %.0f N",
                    radius > 0 ? "crest" : "dip", Math.abs(radius), loads.sum(), weight));
            assertEquals(expected, loads.sum(), 0.002 * weight);
        }
    }
}
