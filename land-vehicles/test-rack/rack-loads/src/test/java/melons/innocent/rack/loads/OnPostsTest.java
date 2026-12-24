package melons.innocent.rack.loads;

import melons.innocent.extended.travel.Springing;
import melons.innocent.rack.spec.Heights;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A vehicle at rest on its posts, against what can be worked out by hand: on plain springs, so many a wheel. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OnPostsTest {

    private static final double NEAR = 1e-3;
    private static final double SPRING = 300;
    private static final double TYRE = 2_500;
    private final Weighed car = new Weighed(List.of(axle(0, 500), axle(-300, 400)), 60);
    private final Weighed truck = new Weighed(List.of(axle(0, 2_500), axle(-500, 1_500), axle(-630, 1_500)), 110);

    private Axle axle(final double along, final double carries) {
        return new Axle(80, along, carries, 50, TYRE, n -> (left, right) -> new Springing.Pushed(
                Math.max(0, n + SPRING * left), Math.max(0, n + SPRING * right)));
    }

    @Test
    void levelItCarriesWhatItWasSaidTo() {
        final Resting level = new OnPosts(car).free(new Heights(2));
        assertEquals(500, level.left().getFirst().load(), NEAR);
        assertEquals(400, level.right().getLast().load(), NEAR);
        assertEquals(0, level.up(), NEAR);
        assertEquals(0, level.roll(), NEAR);
    }

    @ParameterizedTest
    @EnumSource(Stationary.class)
    void allItsWeightOnItsPostsWhateverItsAxles(final Stationary one) {
        assertEquals(car.kilograms(), new OnPosts(car).free(one.heights(2, 15)).posts(), NEAR);
        assertEquals(truck.kilograms(), new OnPosts(truck).free(one.heights(3, 15)).posts(), NEAR);
    }

    /** All four up alike and nothing but its height changes. */
    @Test
    void raisedAsAWhole() {
        final Resting up = new OnPosts(car).free(new Heights(2).both(0, 10).both(1, 10));
        assertEquals(10, up.up(), NEAR);
        assertEquals(500, up.left().getFirst().load(), NEAR);
    }

    /** On a side slope the load that goes across is the weight by its height and the slope, over the track. */
    @Test
    void leaningPutsItsWeightOnTheLowSide() {
        final Resting leant = new OnPosts(car).free(Stationary.SIDE_SLOPE.heights(2, 10));
        final double body = 2 * (450 + 350);
        final double across = leant.right().stream().mapToDouble(Resting.Wheel::load).sum()
                - leant.left().stream().mapToDouble(Resting.Wheel::load).sum();
        assertEquals(body * 60 * Math.tan(Math.toRadians(-leant.roll())) / 80, across, NEAR);
        assertTrue(leant.roll() < 0 && across > 0);
    }

    /** Held, a wheel's load goes up by its spring and its tyre one on the other. */
    @Test
    void heldEachWheelIsItsOwn() {
        final Resting held = new OnPosts(car).held(Stationary.FRONT_WHEEL_UP.heights(2, 10));
        final double both = SPRING * TYRE / (SPRING + TYRE);
        assertEquals(500 + 10 * both / Axle.G, held.left().getFirst().load(), NEAR);
        assertEquals(500, held.right().getFirst().load(), NEAR);
        assertEquals(-10 * both / Axle.G, held.stands(), NEAR);
        assertEquals(10 * TYRE / (SPRING + TYRE), held.left().getFirst().travel(), NEAR);
    }

    @Test
    void whatIsLoadedOverAnAxleIsCarriedByIt() {
        final Resting laden = new OnPosts(car.with(new Weighed.Cargo(300, -300, 60))).free(new Heights(2));
        assertEquals(1, (laden.left().getLast().load() - 400) / 150, 0.03);
        assertEquals(car.kilograms() + 300, laden.posts(), NEAR);
    }

    @Test
    void aPostForEveryWheel() {
        assertThrows(IllegalArgumentException.class, () -> new OnPosts(car).free(new Heights(3)));
    }
}
