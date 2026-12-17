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
 * every building and every road a thing of it, asked of by its own shape wherever the figure goes, so it goes in at a
 * tower's lobby and up by its lifts, or under a block of flats, up its stair, in at a front door, opened by T, and
 * out on its roof. {@code -Dtown.estate=flats} is the town of flats alone. It begins three metres up
 * in the town, facing north, unless {@code -Dbench.at=x,z,yaw,height} says where; as the bot, or with
 * {@code -Dtown.figure=dog} as the robot dog, and either may be chosen while it goes.
 */
public final class TownWalk {

    private TownWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final boolean flats = "flats".equals(System.getProperty("town.estate", ""));
        final TownScene town = new TownScene(flats ? new Town(new Flats()) : new Town());
        final InScene setting = new InScene(town.scene());
        final KeptOut kept = new KeptOut(setting);
        final TownLifts lifts = new TownLifts(town.town(), AtWork.FIGURE);
        final Group group = new Group(kept, Integer.parseInt(System.getProperty("town.group", "1")));
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final String from = flats ? "4.5,-424.5,0,3" : "112.3,-480,0,3";
        new Walk("Melon town: every building there is, on city blocks, its doors to be "
                + "opened and its lifts to be ridden",
                (card, laid) -> new TownPlace(card, laid, town, setting, group, walking, lifts),
                new AtWork(setting, walking, scene -> setting.become(lifts.near(scene)), lifts::motions).told(
                        new Grouped(new Flying((x, z) -> 0, from, kept, walking), group))).run();
    }
}
