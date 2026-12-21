package melons.innocent.core.gauges;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GaugesTest {

    @Test
    void aGaugeFedFromOneThreadAndReadFromAnotherLosesNothingAndCountsNothingTwice() throws InterruptedException {
        final Gauge gauge = new Gauge("%3$s");
        final int fed = 400_000;
        final Thread feeding = new Thread(() -> {
            for (int one = 0; one < fed; one++) {
                gauge.fed(1);
            }
        });
        feeding.start();
        long counted = 0;
        double summed = 0;
        while (feeding.isAlive()) {
            final Reading reading = gauge.read();
            counted += reading.count();
            summed += reading.total();
        }
        feeding.join();
        final Reading last = gauge.read();
        assertEquals(fed, counted + last.count());
        assertEquals(fed, summed + last.total(), 1e-6);
    }

    @Test
    void aReadingEmptiesTheGaugeSoTheNextSaysOnlyWhatCameAfter() {
        final Gauge gauge = new Gauge("%1$s");
        gauge.fed(3);
        gauge.fed(9);
        final Reading first = gauge.read();
        assertEquals(2, first.count());
        assertEquals(6, first.mean(), 1e-12);
        assertEquals(9, first.most(), 1e-12);
        final Reading second = gauge.read();
        assertEquals(0, second.count());
        gauge.fed(0.5);
        assertEquals(0.5, gauge.read().most(), 1e-12);
    }

    @Test
    void eachTaskIsSaidInALineInTheOrderItWasFirstAskedForAndATaskNotFedIsNotSaid() {
        final AtomicLong now = new AtomicLong();
        final Gauges gauges = new Gauges(now::get);
        final Task simulation = gauges.task("The simulation");
        final Task picture = gauges.task("A picture");
        gauges.task("Sound").gauge("a step %1$s ms");
        final Gauge tick = simulation.gauge("%4$s ticks a second; a tick %1$s ms (%2$s at most)");
        final Gauge late = simulation.gauge("begun %1$s ms late (%2$s at most)");
        for (int one = 0; one < 120; one++) {
            tick.fed(one == 7 ? 0.9 : 0.1);
            late.fed(0.05);
        }
        picture.gauge("every %1$s ms (%2$s at most)").fed(33.3);
        now.set(1_000_000_000L);
        final List<String> lines = gauges.said();
        assertEquals(List.of("The simulation: 120 ticks a second; a tick 0.11 ms (0.90 at most); begun 0.05 ms late"
                + " (0.05 at most)", "A picture: every 33.3 ms (33.3 at most)"), lines);
        now.set(2_000_000_000L);
        assertTrue(gauges.said().isEmpty(), "nothing fed since, nothing said");
    }

    @Test
    void theSameWordsAskedForAgainAreTheSameGaugeAndTheSameNameTheSameTask() {
        final Gauges gauges = new Gauges();
        assertTrue(gauges.task("Sound") == gauges.task("Sound"));
        assertTrue(gauges.task("Sound").gauge("x %1$s") == gauges.task("Sound").gauge("x %1$s"));
    }
}
