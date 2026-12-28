package melons.innocent.frame.pickup.axles;

import melons.innocent.extended.travel.Springing;
import melons.innocent.frame.pickup.spec.PickupFrame;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** How hard the light pickup's springs push back at the wheels, front and rear, together and one against the other. */
class SpringingTest {

    private static final double STANDING = 3_800;

    private Springing rear(final SprungOn springs) {
        return springs.under(new PickupFrame()).rear().springing(STANDING);
    }

    /** Newtons to the millimetre at a wheel, both going up. */
    private double stiff(final Springing springs) {
        return (springs.at(1, 1).right() - springs.at(-1, -1).right()) / 20;
    }

    /** The same, one going up as far as the other goes down. */
    private double stiffLeaning(final Springing springs) {
        return (springs.at(-1, 1).right() - springs.at(1, -1).right()) / 20;
    }

    @ParameterizedTest
    @EnumSource(SprungOn.class)
    void standingItPushesAsHardAsItCarriesAndBothSidesAlike(final SprungOn springs) {
        final Springing rear = rear(springs);
        assertEquals(STANDING, rear.at(0, 0).left(), 1e-6);
        assertEquals(rear.at(6, -3).left(), rear.at(-3, 6).right(), 1e-6);
    }

    @Test
    void asStiffAsItsSpringsAreMade() {
        assertEquals(36, stiff(rear(SprungOn.COILS)), 2);
        assertEquals(40, stiff(rear(SprungOn.LEAVES)), 2);
        assertEquals(10.5, stiff(rear(SprungOn.AIR)), 1.5, "a good deal softer, as air is");
    }

    /** The front's bar stiffens it as it leans; a live axle's springs, nearer the middle, are softer then. */
    @Test
    void leaningIsNotAsGoingUp() {
        final Springing front = SprungOn.COILS.under(new PickupFrame()).frontSprings(6_000);
        assertEquals(6_000, front.at(0, 0).right(), 1e-6);
        assertEquals(25, stiff(front), 2);
        assertTrue(stiffLeaning(front) > 1.5 * stiff(front));
        assertTrue(stiffLeaning(rear(SprungOn.LEAVES)) < 0.6 * stiff(rear(SprungOn.LEAVES)));
        assertEquals(stiff(rear(SprungOn.COILS)), stiffLeaning(rear(SprungOn.COILS)), 1e-6);
    }
}
