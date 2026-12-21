package melons.innocent.figures.posed;

import com.example.fxsuite.life.body.Dof;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Proportions;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.life.body.wear.Boots;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The simple gait, with no window: the same stride gives the same figure, cheaply; standing still it is upright and
 * symmetric; its lower sole is on its ground, whatever the ground under each foot; its knees bend only forward; and,
 * its feet not being planted, a foot down slips over the ground by as much as is said, walking and running.
 */
class StrollingTest {

    private static final double TICK = 1.0 / 120;
    private static final int TOUCHES = 10;

    private final Built built = new Built(Proportions.MODEL, new Footwear(
            Boots.INSTANCE.heel() * Proportions.MODEL.scale(), Boots.INSTANCE.under() * Proportions.MODEL.scale()));
    private final Strolling strolling = new Strolling(built);

    @Test
    void theSameStrideGivesTheSameFigureAndIsCheap() {
        assertEquals(strolling.of(0.37, 320, 3, -2).pose(), strolling.of(0.37, 320, 3, -2).pose());
        long sum = 0;
        for (int round = 0; round < 3_000; round++) {
            sum += strolling.of(round * 0.013, 320, 0, round % 7).frame(Part.HEAD).at().hashCode();
        }
        final long began = System.nanoTime();
        final int times = 10_000;
        for (int round = 0; round < times; round++) {
            sum += strolling.of(round * 0.013, 100 + round % 600, 0, round % 7).frame(Part.HEAD).at().hashCode();
        }
        final double each = (System.nanoTime() - began) / 1e6 / times;
        System.out.printf(Locale.ROOT, "the simple gait held in %.4f ms on average (%d)%n", each, sum % 2);
        assertTrue(each < 0.25, "held in " + each + " ms");
    }

    @Test
    void standingStillItIsUprightAndSymmetricOnItsSoles() {
        final Rig rig = strolling.of(0, 0, 0, 0);
        for (final Part[] pair : new Part[][] {{Part.RIGHT_FOOT, Part.LEFT_FOOT}, {Part.RIGHT_HAND, Part.LEFT_HAND},
                {Part.RIGHT_SHIN, Part.LEFT_SHIN}}) {
            assertEquals(rig.frame(pair[0]).at().x(), -rig.frame(pair[1]).at().x(), 0.05, pair[0] + " mirrors");
            assertEquals(rig.frame(pair[0]).at().y(), rig.frame(pair[1]).at().y(), 0.05);
            assertEquals(rig.frame(pair[0]).at().z(), rig.frame(pair[1]).at().z(), 0.05);
        }
        assertEquals(0, rig.frame(Part.HEAD).at().x(), 0.05, "its head over its middle");
        assertEquals(0, Math.min(strolling.low(rig, true), strolling.low(rig, false)), 0.5, "on its soles");
    }

    @Test
    void aFootTheGaitHasDownIsOnItsGroundNoSoleIsInItAndItsKneesBendOnlyForward() {
        double sunk = 0;
        for (final double speed : new double[] {0, 140, 320, 760}) {
            for (int tick = 0; tick < 240; tick++) {
                final double stride = tick / 97.0;
                final double left = tick % 3 == 0 ? 0 : tick % 21;
                final double right = tick % 5 == 0 ? 0 : -(tick % 17);
                final Rig rig = strolling.of(stride, speed, left, right);
                final double soleLeft = strolling.low(rig, true) - left;
                final double soleRight = strolling.low(rig, false) - right;
                final boolean leftDown = strolling.down(stride, speed, true);
                final boolean rightDown = strolling.down(stride, speed, false);
                if (leftDown || rightDown) {
                    final double on = leftDown && (!rightDown || left <= right) ? soleLeft : soleRight;
                    assertTrue(Math.abs(on) < 0.5, "at " + speed + " cm/s, a foot down " + on + " cm off its ground");
                } else {
                    assertTrue(Math.min(soleLeft, soleRight) >= -1e-9, "in its flight, off the ground");
                }
                sunk = Math.min(sunk, Math.min(soleLeft, soleRight));
                assertTrue(Math.min(soleLeft, soleRight) > -1, "a sole " + Math.min(soleLeft, soleRight)
                        + " cm in its ground");
                kneesForward(rig);
            }
        }
        System.out.printf(Locale.ROOT, "a sole comes at most %.2f cm into its ground%n", -sunk);
    }

    /** Each knee of {@code rig} bent forward, sticking out ahead of the line from its hip to its ankle. */
    private void kneesForward(final Rig rig) {
        for (final boolean isLeft : new boolean[] {true, false}) {
            final Part shin = isLeft ? Part.LEFT_SHIN : Part.RIGHT_SHIN;
            assertTrue(rig.pose().get(shin, Dof.KNEE) >= 0, "a knee bent backward");
            final V3 hip = rig.frame(isLeft ? Part.LEFT_THIGH : Part.RIGHT_THIGH).at();
            final V3 knee = rig.frame(shin).at();
            final V3 line = rig.frame(isLeft ? Part.LEFT_FOOT : Part.RIGHT_FOOT).at().minus(hip).unit();
            final V3 out = knee.minus(hip).minus(line.times(knee.minus(hip).dot(line)));
            assertTrue(out.dot(V3.Z) > -0.5, "a knee sticking out backward by " + out.dot(V3.Z));
        }
    }

    @Test
    void aFootDownSlipsOverLevelGroundByNoMoreThanIsSaidWalkingAndRunning() {
        for (final double speed : new double[] {140, 320, 760}) {
            final double[] slips = slips(speed);
            System.out.printf(Locale.ROOT, "at %.0f cm/s a foot down slips at most %.1f cm all told in a stance,"
                    + " %.1f cm on average, over %.0f stances%n", speed,
                    slips[0], slips[1], slips[2]);
            assertTrue(slips[2] > 4, "feet were put down");
            assertTrue(slips[0] < 60, "at " + speed + " cm/s a foot down slips " + slips[0] + " cm in a stance");
        }
    }

    /**
     * How far a foot down slips in a stance going at {@code speed} over level ground, at most and on average, and
     * over how many stances: the point of the sole it is lowest on, gone over the ground from one tick to the next,
     * all told, while the gait has that foot down.
     */
    private double[] slips(final double speed) {
        double cycle = 0;
        double gone = 0;
        double worst = 0;
        double sum = 0;
        int stances = 0;
        final double[] most = new double[2];
        final boolean[] was = new boolean[2];
        double[] at = new double[TOUCHES];
        for (int tick = 0; tick < 1_200; tick++) {
            gone += speed * TICK;
            final double stride = cycle + strolling.turns(speed * TICK, speed);
            final Rig rig = strolling.of(stride, speed, 0, 0);
            final double[] now = new double[TOUCHES];
            for (int touch = 0; touch < TOUCHES; touch++) {
                now[touch] = gone + rig.contacts().get(touch).z();
            }
            for (int foot = 0; foot < 2; foot++) {
                final boolean down = tick >= 240 && strolling.down(stride, speed, foot == 1)
                        && strolling.down(cycle, speed, foot == 1);
                if (down) {
                    final int on = lowest(rig, foot == 1);
                    most[foot] += Math.abs(now[on] - at[on]);
                } else if (was[foot]) {
                    worst = Math.max(worst, most[foot]);
                    sum += most[foot];
                    stances++;
                    most[foot] = 0;
                }
                was[foot] = down;
            }
            at = now;
            cycle = stride;
        }
        return new double[] {worst, sum / Math.max(1, stances), stances};
    }

    /** Which of the points the {@code left} or right foot of {@code rig} meets the ground by is lowest. */
    private int lowest(final Rig rig, final boolean left) {
        int low = left ? TOUCHES / 2 : 0;
        for (int at = low; at < (left ? TOUCHES : TOUCHES / 2); at++) {
            low = rig.contacts().get(at).y() < rig.contacts().get(low).y() ? at : low;
        }
        return low;
    }
}
