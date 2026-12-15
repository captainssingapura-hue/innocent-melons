package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;

import java.io.IOException;
import java.util.List;

/**
 * Melon town, flown round on the jets with the camera behind the figure as on every walk: no engine of the game is
 * attached. Round the figure the spatial index shows every metre cell and ten-metre cell it reaches into, and the
 * console lists what it meets in them. It is kept out of the blocks of flats, roughly, to a metre, by the same
 * index. It begins three metres up in the town, facing north, unless {@code -Dbench.at=x,z,yaw,height} says where; as
 * the bot, or with {@code -Dtown.figure=dog} as the robot dog, and either may be chosen while it goes.
 */
public final class TownWalk {

    private TownWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Town town = new Town();
        final Indexed indexed = new Indexed(town);
        final KeptOut kept = new KeptOut(indexed);
        final Group group = new Group(kept, Integer.parseInt(System.getProperty("town.group", "1")));
        final Engines walking = new Engines(indexed, List.of(new SurfaceWalk(indexed), new FourWalk(indexed)));
        new Walk("Melon town: a square kilometre of high-rise flats, and the spatial index's cells round the figure",
                (card, laid) -> new TownPlace(card, laid, town, indexed, group, walking),
                new Grouped(new Flying((x, z) -> 0, "4.5,-424.5,0,3", kept, walking), group)).run();
    }
}
