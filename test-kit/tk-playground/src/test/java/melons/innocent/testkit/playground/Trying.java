package melons.innocent.testkit.playground;

import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.Locale;
import java.util.Optional;

/** A figure sent along a lane with no window, keeping on ahead until it is over, has fallen, or has had its time. */
record Trying(Playground playground, int engine, double size, boolean running) {

    Outcome along(final Lane lane) {
        playground.sized(size);
        final Engines engines = playground.engines();
        engines.chosen(engine);
        final Watched watched = new Watched(lane);
        engines.telling(watched::told);
        final Vec3 start = new Vec3(lane.start().across(), lane.start().up() + 2, lane.start().along());
        engines.sent(start, lane.yaw());
        // time enough to go along it twice at its pace, and to climb what is in it at every tread
        final double seconds = 2 * lane.far() / ((running ? 760 : 320) * size) + 8;
        final Flown flown = new Flown(new Scripted(String.format(Locale.ENGLISH, ":0.3;%sW:%.1f",
                running ? "" : "SHIFT+", seconds)), Optional.empty(), Optional.empty(), (x, z) -> 0, new Bot(),
                new Aloft(start, lane.yaw(), 3), new KeptOut(playground), engines);
        while (!flown.over() && !watched.over() && watched.outcome() != Outcome.FELL) {
            flown.stepped(1.0 / 120);
        }
        return watched.outcome();
    }
}
