package melons.innocent.demos.town;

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

/**
 * Melon town, flown round and walked about, with the camera behind the figure as on every walk. The town is one scene:
 * every block of flats and every road a thing of it, asked of by its own shape wherever the figure goes, so it goes in
 * under a block, up its stair, in at a flat's front door, opened by T, and out on its roof. It begins three metres up
 * in the town, facing north, unless {@code -Dbench.at=x,z,yaw,height} says where; as the bot, or with
 * {@code -Dtown.figure=dog} as the robot dog, and either may be chosen while it goes.
 */
public final class TownWalk {

    private TownWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final TownScene town = new TownScene(new Town());
        final InScene setting = new InScene(town.scene());
        final KeptOut kept = new KeptOut(setting);
        final Group group = new Group(kept, Integer.parseInt(System.getProperty("town.group", "1")));
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        new Walk("Melon town: a square kilometre of high-rise flats, every door of them to be opened",
                (card, laid) -> new TownPlace(card, laid, town, setting, group, walking),
                new AtWork(setting, walking, scene -> { }).told(
                        new Grouped(new Flying((x, z) -> 0, "4.5,-424.5,0,3", kept, walking), group))).run();
    }
}
