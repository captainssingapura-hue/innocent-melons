package melons.innocent.testkit.trial;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Umbrella;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The test ground is clear of whatever stands on its level, begins past it, and is as big as that asks. */
class TrialGroundTest {

    private final Bounds car = new Bounds(new Spot(-95, 0, -365), new Spot(95, 186, 72));
    private final Bounds truck = new Bounds(new Spot(-125, 0, -780), new Spot(125, 340, 140));

    /** How high the ground is at a place, by asking what is there from above. */
    private double high(final Umbrella ground, final double across, final double along) {
        double low = 0;
        for (double up = 0; up < 500; up += 0.5) {
            if (!in(ground, new Spot(across, up, along))) {
                return low;
            }
            low = up;
        }
        return low;
    }

    private boolean in(final Umbrella ground, final Spot spot) {
        return ground.parts(new Bounds(spot, spot)).stream().map(ground::part).anyMatch(part -> part.umbrella().form()
                .orElseThrow().off(part.stands().inward(spot)).far() <= 0);
    }

    @Test
    void whatIsTriedStandsClearOfItAllOnTheLevel() {
        for (final Bounds tried : List.of(car, truck)) {
            final TrialGround ground = new TrialGround(tried);
            assertTrue(ground.umbrella().parts(tried).isEmpty());
            for (final Lane lane : ground.lanes()) {
                final Spot by = lane.start().minus(new Spot(tried.middle().across(), 0, tried.middle().along()));
                assertTrue(ground.umbrella().parts(new Bounds(tried.least().plus(by), tried.most().plus(by)))
                        .isEmpty(), lane.name() + " begins on the level");
                assertEquals(0, high(ground.umbrella(), lane.end().across(), lane.end().along()), lane.name());
            }
        }
    }

    @Test
    void itsSlopesAreAsSteepAsTheyAreSaidToBe() {
        final TrialGround ground = new TrialGround(car);
        final Lane slope = ground.lanes().get(1);
        final double begins = car.least().along() + 1.4 * 437;
        final double at = slope.start().across();
        assertEquals(17, Math.toDegrees(Math.atan2(high(ground.umbrella(), at, begins + 300)
                - high(ground.umbrella(), at, begins + 100), 200)), 0.5);
        final Lane side = ground.lanes().get(2);
        assertEquals(15, Math.toDegrees(Math.atan2(high(ground.umbrella(), side.start().across() + 80, begins + 800)
                - high(ground.umbrella(), side.start().across() - 80, begins + 800), 160)), 0.5);
    }

    @Test
    void itsStepsAndDitchesGoByTheThing() {
        final double cars = highest(car, 4) / 437;
        assertEquals(cars, highest(truck, 4) / 920, 0.002);
        // the ditch goes down to the level between its banks, and its banks are level
        final TrialGround ground = new TrialGround(car);
        final double across = ground.lanes().get(5).start().across();
        boolean before = false;
        boolean open = false;
        int ditches = 0;
        for (double along = car.most().along(); along < ground.lanes().get(5).end().along(); along += 2) {
            final double high = high(ground.umbrella(), across, along);
            if (before && high == 0) {
                open = true;
            } else if (open && high > 30) {
                ditches++;
                open = false;
            }
            before = high > 30;
        }
        assertEquals(2, ditches);
        assertFalse(before, "and off it again");
    }

    private double highest(final Bounds tried, final int lane) {
        final TrialGround ground = new TrialGround(tried);
        double most = 0;
        for (double along = tried.most().along(); along < ground.lanes().get(lane).end().along(); along += 20) {
            most = Math.max(most, high(ground.umbrella(), ground.lanes().get(lane).start().across(), along));
        }
        return most;
    }
}
