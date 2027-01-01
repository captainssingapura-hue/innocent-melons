package melons.innocent.core.flying;

import java.util.List;

import melons.innocent.core.air.Air;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.FanJet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An airliner's jets: slow to come up, and the weaker the faster and the higher they go. */
class JetsTest {

    private final FanJet two = new FanJet(2, 100_000, 9, 5_000);

    private Jets after(final Jets from, final double asked, final double seconds) {
        Jets now = from;
        for (int k = 0; k < seconds * 100; k++) {
            now = now.given(asked * two.limit(), 0.01);
        }
        return now;
    }

    @Test
    void itComesUpSlowlyAtFirst() {
        final Jets one = after(new Jets(two), 1, 1);
        assertTrue(one.works().getFirst() < 0.15, () -> "at " + one.works());
        assertTrue(after(one, 1, 3).works().getFirst() < 0.9);
        assertEquals(1, after(one, 1, 9).works().getFirst(), 1e-9);
    }

    /** Of four of which the inner two can push back, asked to, the outer ones idle. */
    @Test
    void askedToPushBackOnlyThoseThatCanComeUp() {
        final FanJet four = new FanJet(4, 100_000, 9, 5_000, 2);
        final Jets back = after(new Jets(four), -1.4, 10);
        assertEquals(List.of(0.05, 0.7, 0.7, 0.05), back.works());
    }

    @Test
    void itPullsLessTheFasterItGoesAndTheHigher() {
        final Jets full = after(new Jets(two), 1, 10);
        final Air sea = new Air();
        final Air high = new Air(0.36, new Spot(0, 0, 0));
        assertEquals(200_000, full.in(sea, 0).pulls(), 1);
        assertEquals(150_000, full.in(sea, 85).pulls(), 12_000);
        assertEquals(43_000, full.in(high, 233).pulls(), 5_000);
    }

    @Test
    void itIsHotterTheHarderItWorksAndLongInCooling() {
        final Jets idles = new Jets(two);
        final Jets full = after(idles, 1, 25);
        assertTrue(full.hot().getFirst() > idles.hot().getFirst() + 300, () -> "at " + full.hot());
        final Jets one = after(full.switched(new Switched(true, List.of(0))), 1, 10);
        assertTrue(one.hot().getFirst() < full.hot().getFirst() && one.hot().getFirst() > 300, () -> "at " + one.hot());
        assertEquals(full.hot().getLast(), one.hot().getLast(), 5);
    }

    @Test
    void stoppedItRunsDownAndTheOtherGoesOn() {
        final Jets full = after(new Jets(two), 1, 10);
        final Jets one = after(full.switched(new Switched(true, List.of(0))), 1, 5);
        assertEquals(0, one.pulls(0));
        assertEquals(100_000, one.pulls(1), 1);
        assertEquals(1, one.run());
        assertTrue(one.fuel() < full.fuel());
        assertEquals(two.fuel() - one.fuel(), one.spent(), 1e-9);
    }
}
