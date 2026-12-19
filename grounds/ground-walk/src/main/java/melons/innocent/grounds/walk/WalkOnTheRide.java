package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import melons.innocent.testkit.umbrella.AtWork;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * A flight and a walk about whatever is tried on the ride, by the bot or the robot dog: land on it and be carried,
 * moved and turned and all, while going about it.
 *
 * @param title what the walk's window is called
 * @param ride  the ride and what is on it
 * @param first where a run starts unless {@code -Dbench.at=} says otherwise: across, along, round and how high
 */
public record WalkOnTheRide(String title, OnTheRide ride, String first) {

    /** Opens the walk, and returns once it is over. */
    public void run() throws IOException {
        final InScene setting = new InScene(ride.scene());
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        new Walk(title, (card, look) -> new RidePlace(card, look, ride, setting::scene, Optional.of(walking)),
                new AtWork(setting, walking, scene -> { }, ride::movers).told(new Flying((x, z) -> 0, first,
                        new KeptOut(setting), walking))).run();
    }
}
