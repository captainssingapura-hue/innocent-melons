package melons.innocent.core.collision;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Standing;
import org.junit.jupiter.api.Test;

/** What a car's body touches going its way and turning on it: spun, pitched and rolled over, about its middle. */
class TouchedOnTheWayTest {

    private static final Spot UP = new Spot(0, 1, 0);
    private static final Spot AHEAD = new Spot(0, 0, 1);
    /** Two metres wide, five long and 1.4 high, in two boxes, its middle where its frame's is. */
    private final Body car = new Body(List.of(new Bounds(new Spot(-100, -70, -250), new Spot(100, 10, 250)), new Bounds(
            new Spot(-85, 10, -200), new Spot(85, 70, 80))));

    private Standing block(final String name, final Spot least, final Spot most) {
        final Changes changes = new Scene().changes().rooted(name, new Plain(new Bounds(least, most)), new Frame());
        return changes.scene().standing(new Path(name));
    }

    private List<Touch> touches(final Frame from, final Frame to, final Standing... solids) {
        return new Colliding().touches(List.of(solids), car, new Way(from, to));
    }

    private Turn turned(final Spot about, final double degrees) {
        return new Turn(about, Math.toRadians(degrees));
    }

    private Standing wall() {
        return block("wall", new Spot(103, -100, -2_000), new Spot(130, 100, 2_000));
    }

    @Test
    void alongAWallAHandOffItTouchesNothingHoweverFast() {
        assertEquals(List.of(), touches(new Frame(), new Frame(new Spot(0, 0, 400)), wall()));
    }

    @Test
    void spunOnTheSpotItsEndSwingsIntoTheWall() {
        final List<Touch> touches = touches(new Frame(), new Frame(new Spot(0, 0, 0), turned(UP, 3)), wall());
        assertTrue(touches.stream().allMatch(one -> one.what().thing().equals("wall") && one.out().across() < -0.99));
        // its nose goes right as it turns right, and its tail left
        assertTrue(!touches.isEmpty() && touches.stream().allMatch(one -> one.own().along() > 0 && one.own().across()
                == 100), touches::toString);
    }

    @Test
    void rolledOverItsRoofComesDownOnWhatIsBesideIt() {
        final Standing block = block("block", new Spot(75, 40, -50), new Spot(300, 60, 50));
        final Frame leaning = new Frame(new Spot(0, 0, 0), turned(AHEAD, 10));
        assertEquals(List.of(), touches(leaning, leaning, block("block", new Spot(110, 40, -50), new Spot(300, 60,
                50))));
        assertTrue(touches(new Frame(new Spot(-14, 0, 0)), new Frame(new Spot(-14, 0, 0), turned(AHEAD, -12)), block)
                .stream().anyMatch(one -> one.own().up() > 10));
    }

    @Test
    void pitchedItsNoseGoesDownOntoWhatItWouldHaveClearedLevel() {
        final Standing step = block("step", new Spot(-300, -200, 150), new Spot(300, -74, 400));
        final Frame level = new Frame(new Spot(0, 0, 0));
        assertEquals(List.of(), touches(level, new Frame(new Spot(0, 0, 20)), step));
        final List<Touch> touches = touches(level, new Frame(new Spot(0, 0, 20), turned(new Spot(1, 0, 0), 3)), step);
        assertTrue(!touches.isEmpty() && touches.stream().allMatch(one -> one.own().up() == -70 && one.own().along()
                > 100), touches::toString);
    }

    @Test
    void onItsRoofItIsHeldAtTheRoofsCorners() {
        final Turn over = turned(AHEAD, 180);
        final List<Touch> touches = touches(new Frame(new Spot(0, 70, 0), over), new Frame(new Spot(0, 69, 0), over),
                block("ground", new Spot(-2_000, -100, -2_000), new Spot(2_000, 0, 2_000)));
        for (final double across : new double[] {-85, 85}) {
            for (final double along : new double[] {-200, 80}) {
                assertTrue(touches.stream().anyMatch(one -> one.own().equals(new Spot(across, 70, along))),
                        touches::toString);
            }
        }
        assertTrue(touches.size() <= 5 && touches.stream().allMatch(one -> one.out().up() > 0.999));
    }

    @Test
    void aWallNoThickerThanAHandIsNotGoneThroughUnseen() {
        final List<Touch> touches = touches(new Frame(), new Frame(new Spot(0, 0, 900)), block("wall", new Spot(-500,
                -100, 400), new Spot(500, 100, 405)));
        assertTrue(!touches.isEmpty() && touches.stream().allMatch(one -> one.out().along() < -0.99 && Math.abs(one
                .plane() + 400) < 1e-6), touches::toString);
    }

    @Test
    void aPostAgainstTheMiddleOfItsSideIsFound() {
        final List<Touch> touches = touches(new Frame(), new Frame(new Spot(20, 0, 0)), block("post", new Spot(110,
                -200, 41), new Spot(114, 200, 45)));
        assertTrue(!touches.isEmpty() && touches.stream().allMatch(one -> one.out().across() < -0.99),
                touches::toString);
    }

    /** A wall of many lengths, its side where across is 100.4. */
    private Standing[] lengths() {
        final Standing[] lengths = new Standing[20];
        for (int k = 0; k < lengths.length; k++) {
            lengths[k] = block("length " + k, new Spot(100.4, -100, k * 90 - 900), new Spot(130, 100, k * 90 - 810));
        }
        return lengths;
    }

    @Test
    void noJoinStopsTheCornerOfWhatComesAtTheWallAslant() {
        for (final double aslant : new double[] {2, 10, 40}) {
            final Turn heads = turned(UP, aslant);
            final double corner = heads.turned(new Spot(100, 0, 250)).across();
            for (double in = -0.8; in < 1; in += 0.3) {
                for (double along = 0; along < 90; along += 1.5) {
                    final Spot at = new Spot(100.4 - corner + in, 0, along);
                    final List<Touch> touches = touches(new Frame(at, heads), new Frame(at.plus(heads.turned(AHEAD)
                            .times(15)), heads), lengths());
                    assertTrue(!touches.isEmpty(), "at " + aslant + ", " + in + ", " + along);
                    touches.forEach(one -> assertTrue(one.out().across() < -0.99, one::toString));
                }
            }
        }
    }

    @Test
    void whatLeansALittleIsPushedStraightOutOfTheWallAtItsJoinsToo() {
        final Turn leans = turned(AHEAD, 1.5).then(turned(new Spot(1, 0, 0), 1));
        for (double aslant = 4; aslant < 45; aslant += 8) {
            final Turn heads = leans.then(turned(UP, aslant));
            final double corner = Math.max(heads.turned(new Spot(100, -70, 250)).across(), heads.turned(new Spot(100,
                    70, 250)).across());
            for (double off = 0.1; off < 1; off += 0.2) {
                for (double along = 0; along < 90; along += 3) {
                    final Spot at = new Spot(100.4 - corner - off, 0, along);
                    touches(new Frame(at, heads), new Frame(at.plus(new Spot(0.5, 0, 15)), heads), lengths()).forEach(
                            one -> assertTrue(one.out().across() < -0.985, one::toString));
                }
            }
        }
    }

    @Test
    void inACornerBothItsWallsHoldIt() {
        final List<Touch> touches = touches(new Frame(), new Frame(new Spot(5, 0, 5)), block("side", new Spot(100.4,
                -100, -2_000), new Spot(130, 100, 280)), block("end", new Spot(-500, -100, 250.4), new Spot(500, 100,
                        280)));
        assertTrue(touches.stream().anyMatch(one -> one.out().across() < -0.99));
        assertTrue(touches.stream().anyMatch(one -> one.out().along() < -0.99));
    }

    @Test
    void theJoinsOfAWallOfManyLengthsStopNothingThatGoesAlongIt() {
        final Standing[] lengths = lengths();
        for (double along = 0; along < 90; along += 3) {
            final Spot at = new Spot(0, 0, along);
            touches(new Frame(at), new Frame(at.plus(new Spot(0.2, 0, 30))), lengths).forEach(one -> assertTrue(one
                    .out().across() < -0.99, one::toString));
        }
    }
}
