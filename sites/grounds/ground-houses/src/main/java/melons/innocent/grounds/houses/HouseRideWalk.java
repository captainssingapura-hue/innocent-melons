package melons.innocent.grounds.houses;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import melons.innocent.grounds.walk.RidePlace;
import melons.innocent.houses.walk.Roofed;
import melons.innocent.testkit.umbrella.AtWork;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * A walk about a village house on the turntable on the shuttle: land before its front, go in at its way in and stand
 * within while the table turns and the shuttle goes, by the bot or the robot dog ({@code -Dpitch.figure=dog}), under
 * a roof whose tiles go with it, each drawn where the scene has the house.
 */
public final class HouseRideWalk {

    private HouseRideWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final HouseRide house = new HouseRide();
        final InScene setting = new InScene(house.ride().scene());
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        new Walk("A village house on a turntable that is mounted on a shuttle", (card, laid) -> new Roofed(card, laid,
                new RidePlace(card, laid, house.ride(), setting::scene, Optional.of(walking)), house.roofs(),
                setting::scene), new AtWork(setting, walking, scene -> { }, house.ride()::movers).told(new Flying(
                        (x, z) -> 0, "0,8,180,2", new KeptOut(setting), walking))).run();
    }
}
