package melons.innocent.core.vehicles;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What a vehicle goes over is found from where its boxes and tyres are. */
class ClearanceTest {

    private Clearance clearance(final Sheet sheet) {
        return new Clearance(sheet, ((Carried.OnWheels) sheet.carried()).axles());
    }

    @Test
    void theSteepestSlopeJustTouchesTheTyreAndTheCornerTogether() {
        final Sheet sheet = new Samples().car(2.8);
        final double steep = clearance(sheet).front();
        // how far the front corner, 0.9 m ahead and 0.25 m up, is from the slope under a tyre 0.4 m round
        final double over = 0.25 * Math.cos(steep) - 0.9 * Math.sin(steep) - 0.4 * Math.cos(steep) + 0.4;
        assertEquals(0, over, 1e-9);
        assertTrue(steep > Math.toRadians(12) && steep < Math.toRadians(25), "about what such a car can: " + steep);
    }

    @Test
    void theLowerAndTheFurtherOutItReachesTheLessSteepASlope() {
        final Clearance as = clearance(new Samples().car(2.8));
        final Clearance lower = clearance(new Samples().car(2.8).within(new Spot(-0.9, 0.1,
                -3.6), new Spot(0.9, 1.7, 0.9)));
        assertTrue(lower.front() < as.front() && lower.back() < as.back());
        assertEquals(0.1, lower.under(), 1e-12);
    }

    @Test
    void whatReachesNoFurtherThanItsTyresCanMeetAWall() {
        assertEquals(Math.PI / 2, clearance(new Samples().bike()).front(), 1e-9);
    }
}
