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

    /** Which of the playground's engines is the robot, and how much slower it goes than a figure on two legs. */
    static final int FOUR = 3;
    private static final double SLOWER = 0.4;
    /** One that has not gone so far in a step for so many of them is not going anywhere. */
    private static final double MOVED = 0.02;
    private static final int GIVEN_UP = 360;

    Outcome along(final Lane lane) {
        playground.sized(size);
        final Engines engines = playground.engines();
        engines.chosen(engine);
        final Watched watched = new Watched(lane);
        final Vec3 start = new Vec3(lane.start().across(), lane.start().up() + 2, lane.start().along());
        engines.sent(start, lane.yaw());
        final Steered steered = new Steered(lane, running, size * (engine == FOUR ? SLOWER : 1));
        engines.telling((doing, feet) -> {
            watched.told(doing, feet);
            steered.at(feet);
        });
        final Flown flown = new Flown(steered, Optional.empty(), Optional.empty(), (x, z) -> 0, new Bot(),
                new Aloft(start, lane.yaw(), 3), new KeptOut(playground), engines);
        Vec3 last = start;
        int still = 0;
        while (!flown.over() && !watched.settled() && still < GIVEN_UP) {
            flown.stepped(1.0 / 120);
            final Vec3 now = flown.shown(1).feet();
            still = now.minus(last).length() < MOVED ? still + 1 : 0;
            last = now;
        }
        return watched.outcome();
    }
}
