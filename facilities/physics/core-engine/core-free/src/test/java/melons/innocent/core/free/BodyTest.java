package melons.innocent.core.free;

import java.util.List;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Path;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A body free to go and turn any way. */
class BodyTest {

    private static final double STEP = 1.0 / 480;

    private Body body(final Moves moves) {
        return new Body(100, new Spot(40, 60, 20), moves);
    }

    @Test
    void pushedAtItsMiddleItGoesAndPushedBesideItTurnsToo() {
        final Body body = body(new Moves(new Spot(0, 5, 0), new Turn()));
        body.pushed(new Spot(0, 0, 100), body.out(new Spot(0, 0, 0)));
        body.hastened(1);
        assertEquals(1, body.goes().along(), 1e-9);
        assertEquals(0, body.spins().length(), 1e-9);
        body.pushed(new Spot(0, 0, 100), body.out(new Spot(0.6, 0, 0)));
        body.hastened(1);
        assertEquals(2, body.goes().along(), 1e-9);
        assertEquals(-1, body.spins().up(), 1e-9, "its right pushed ahead, it turns to its left");
    }

    @Test
    void itIsStoppedByWhatItMeetsAndThrowsNothingBack() {
        final Body body = body(new Moves(new Spot(0, 0.5, 0), new Turn(), new Spot(0, -3, 0), new Spot(0, 0, 0)));
        final Scraping scraping = new Scraping(List.of(new Met(new Path("ground"), new Spot(0, -0.5, 0), new Spot(0, 1,
                0), 0)));
        scraping.begun(body);
        scraping.struck(body, STEP);
        scraping.ended(STEP);
        assertEquals(0, body.goes().up(), 1e-9);
        assertEquals(1, scraping.met());
        assertTrue(scraping.hardest() > 0);
    }
}
