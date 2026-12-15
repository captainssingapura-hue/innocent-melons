package melons.innocent.testkit.playground;

import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Doing;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The walk engine chosen while the figure walks: it goes on from where it is, on its feet again at once. */
class EnginesTest {

    private final Playground playground = new Playground();
    private final Engines engines = playground.engines();
    private final Flown flown = new Flown(new Scripted("W:30"), Optional.empty(), Optional.empty(), (x, z) -> 0,
            new Bot(), new Aloft(new Vec3(0, 100, 0), 0, 3), new KeptOut(playground), engines);

    private void stepped(final int steps) {
        for (int step = 0; step < steps; step++) {
            flown.stepped(1.0 / 120);
        }
    }

    @Test
    void chosenWhileItWalksEachEngineTakesTheFigureOnFromWhereItIs() {
        final Lane ramp = playground.lanes().stream().filter(lane -> lane.name().startsWith("15 street")).findFirst()
                .orElseThrow();
        engines.sent(new Vec3(0, 2, ramp.start().along()), 0);
        stepped(240);
        double before = flown.shown(1).feet().z();
        double high = flown.shown(1).feet().y();
        for (final int which : new int[] {1, 0, 1, 0}) {
            engines.chosen(which);
            stepped(30);
            final Vec3 feet = flown.shown(1).feet();
            assertEquals(Doing.ON_ITS_FEET, engines.doing(), "on its feet a quarter of a second after, by "
                    + engines.name());
            assertTrue(feet.z() > before + 50, "and going on: from " + before + " to " + feet.z());
            assertEquals(high, feet.y(), 25, "at about the height it was");
            before = feet.z();
            high = feet.y();
        }
    }

    @Test
    void onItsJetsItStaysOnThemWhicheverIsChosen() {
        assertEquals(Doing.ON_ITS_JETS, engines.doing());
        engines.chosen(1);
        stepped(5);
        assertEquals(Doing.ON_ITS_JETS, engines.doing());
        engines.chosen(0);
        assertEquals(Doing.ON_ITS_JETS, engines.doing());
    }
}
