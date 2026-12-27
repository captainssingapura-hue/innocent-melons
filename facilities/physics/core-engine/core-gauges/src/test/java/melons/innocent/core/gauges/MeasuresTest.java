package melons.innocent.core.gauges;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The gauges read once, as figures and as lines: both say the same, and what was not fed is in neither. */
class MeasuresTest {

    private final AtomicLong now = new AtomicLong();
    private final Gauges gauges = new Gauges(now::get);

    @Test
    void oneReadingHasTheFiguresAndTheLines() {
        final Gauge read = gauges.task("A picture").gauge("read", "read %1$s ms (%2$s at most)");
        gauges.task("A picture").gauge("the card", "the card %1$s ms");
        final Gauge tick = gauges.task("The simulation").gauge("a tick", "%4$s ticks a second");
        read.fed(1);
        read.fed(3);
        tick.fed(5);
        now.set(2_000_000_000L);

        final Measures measures = gauges.read();

        assertEquals(List.of("read", "a tick"), measures.all().stream().map(Measured::name).toList());
        assertEquals(new Reading(2, 4, 3), measures.all().getFirst().reading());
        assertEquals(1, measures.all().getFirst().often());
        assertEquals(List.of("A picture: read 2.00 ms (3.00 at most)", "The simulation: 0.50 ticks a second"), measures
                .said());
        assertEquals(List.of(), gauges.said(), "read, they are empty");
    }
}
