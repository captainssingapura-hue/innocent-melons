package melons.innocent.testkit.playground;

import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.Optional;

/**
 * A figure sent along a lane with no window, keeping on until it is over, has fallen and come down, or has had its
 * time.
 */
record Trying(Playground playground, int engine, double size, boolean running) {

    Outcome along(final Lane lane) {
        playground.sized(size);
        final Engines engines = playground.engines();
        engines.chosen(engine);
        final Watched watched = new Watched(lane);
        final Vec3 start = new Vec3(lane.start().across(), lane.start().up() + 2, lane.start().along());
        engines.sent(start, lane.yaw());
        final Steered steered = new Steered(lane, running, size);
        engines.telling((doing, feet) -> {
            watched.told(doing, feet);
            steered.at(feet);
        });
        final Flown flown = new Flown(steered, Optional.empty(), Optional.empty(), (x, z) -> 0, new Bot(),
                new Aloft(start, lane.yaw(), 3), new KeptOut(playground), engines);
        while (!flown.over() && !watched.settled()) {
            flown.stepped(1.0 / 120);
        }
        return watched.outcome();
    }
}
