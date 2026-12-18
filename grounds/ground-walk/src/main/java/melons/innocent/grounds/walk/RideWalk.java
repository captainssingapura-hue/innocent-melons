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
 * A flight and a walk about a garden that is installed on a turntable mounted on a shuttle: land on the garden and be
 * carried, turned and all, while walking its hill. Opened with {@code -Dground.main=RideWalk}.
 */
public final class RideWalk {

    private RideWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Ride ride = new Ride();
        final InScene setting = new InScene(ride.scene());
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        new Walk("A garden installed on a turntable that is mounted on a shuttle",
                (card, look) -> new RidePlace(card, look, ride, setting::scene, Optional.of(walking)),
                new AtWork(setting, walking, scene -> { }, ride::movers).told(new Flying((x, z) -> 0, "0,-22,0,9",
                        new KeptOut(setting), walking))).run();
    }
}
