package melons.innocent.core.subworld;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Flying by leaning, with nothing round it but, in some, a wall. */
class QuadcopterTest {

    private static final double TICK = 1.0 / 120;
    private static final double EARTH = 981;
    private static final double MOON = 162;
    private static final double FAST = 60 / 0.036;

    private final Quadcopter engine = new Quadcopter(new Rotors(1));
    private final Room open = box -> true;
    private final Spot still = new Spot(0, 0, 0);

    private Hovering at(final Spot going) {
        return new Hovering(new Spot(0, 1_000, 0), 0, going, new Spot(0, 1, 0));
    }

    private Hovering flown(final Hovering from, final Spot wanted, final Room room, final double pull,
                           final double seconds) {
        Hovering now = from;
        for (int tick = 0; tick < seconds * 120; tick++) {
            now = engine.flown(now, wanted, 0, room, pull, TICK);
        }
        return now;
    }

    @Test
    void askedNothingItKeepsItsPlaceAndItsHeightForAMinute() {
        final Hovering now = flown(at(still), still, open, EARTH, 60);
        assertTrue(now.feet().minus(new Spot(0, 1_000, 0)).length() < 1, "where it was: " + now);
    }

    @Test
    void askedAheadItLeansAheadFirstComesToItsSpeedAndFliesLevelThere() {
        Hovering now = at(still);
        double leant = 0;
        double fastest = 0;
        for (int tick = 0; tick < 8 * 120; tick++) {
            now = engine.flown(now, new Spot(0, 0, FAST), 0, open, EARTH, TICK);
            leant = Math.max(leant, now.leans());
            fastest = Math.max(fastest, now.going().along());
            assertTrue(tick > 60 || now.up().along() > 0 && now.going().along() >= 0, "it leans the way it goes");
            assertEquals(1_000, now.feet().up(), 1, "its height is kept however it leans");
        }
        assertEquals(35, leant, 0.5);
        assertEquals(FAST, now.going().along(), FAST * 0.01);
        assertTrue(fastest < FAST * 1.05, "and no faster: " + fastest);
        assertTrue(now.leans() < 1, "level at a steady speed: " + now.leans());
    }

    /** How far it goes, from full speed ahead, until it stands; it may not swing back. */
    private double stops(final double pull, final double within) {
        Hovering now = at(new Spot(0, 0, FAST));
        double back = 0;
        for (int tick = 0; tick < within * 120; tick++) {
            now = engine.flown(now, still, 0, open, pull, TICK);
            back = Math.min(back, now.going().along());
        }
        assertTrue(now.going().length() < 5, "it stands: " + now);
        assertTrue(back > -FAST * 0.02, "and did not swing back: " + back);
        return now.feet().along();
    }

    @Test
    void letGoItStopsInTheWayTheReckoningGivesOnTheEarthAndOnTheMoon() {
        final double slows = Math.tan(Math.toRadians(35));
        final double earth = FAST * FAST / (2 * EARTH * slows);
        final double moon = FAST * FAST / (2 * MOON * slows);
        // a little longer than at its steepest all the way: it takes time to lean, and levels as it comes to a stand
        assertEquals(earth * 1.2, stops(EARTH, 8), earth * 0.2);
        assertEquals(moon * 1.05, stops(MOON, 30), moon * 0.05);
    }

    @Test
    void aWallStopsItTheWayItIsInTheWayAndItGoesOnAlongIt() {
        final Bounds wall = new Bounds(new Spot(-5_000, 0, 500), new Spot(5_000, 3_000, 520));
        final Room room = box -> !box.overlaps(wall);
        final Hovering now = flown(at(still), new Spot(300, 0, 300), room, EARTH, 6);
        assertTrue(now.feet().along() < 500 - 50, "this side of the wall: " + now);
        assertTrue(now.feet().across() > 1_200, "and on along it: " + now);
        assertTrue(new Rotors(1).fit(room, now), "no part of it in the wall");
        final Hovering away = flown(now, new Spot(0, 0, -300), room, EARTH, 3);
        assertTrue(away.feet().along() < now.feet().along() - 400, "and it comes away from it: " + away);
    }

    @Test
    void runIntoAWallAndLetGoItLevelsAndIsNotLeftLeaningOnIt() {
        final Bounds wall = new Bounds(new Spot(-5_000, 0, 500), new Spot(5_000, 3_000, 520));
        final Room room = box -> !box.overlaps(wall);
        final Hovering ran = flown(at(still), new Spot(0, 0, FAST / 2), room, EARTH, 4);
        final Hovering left = flown(flown(ran, new Spot(0, 0, -FAST), room, EARTH, 0.1), still, room, EARTH, 3);
        assertTrue(left.leans() < 1 && left.going().length() < 5, "level and at a stand: " + left);
    }

    @Test
    void itIsAsWideAsItsPropellersAndCannotPassADoorwayButPassesAGate() {
        for (final double wide : new double[] {90, 170}) {
            final Bounds left = new Bounds(new Spot(-5_000, 0, 300), new Spot(-wide / 2, 3_000, 320));
            final Bounds right = new Bounds(new Spot(wide / 2, 0, 300), new Spot(5_000, 3_000, 320));
            final Hovering now = flown(at(still), new Spot(0, 0, 200), box -> !box.overlaps(left)
                    && !box.overlaps(right), EARTH, 6);
            assertEquals(wide > 138, now.feet().along() > 500, wide + " cm wide: " + now);
        }
    }
}
