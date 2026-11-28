package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Flying;

import java.io.IOException;

/**
 * Melon town, flown round on the jets with the camera behind the figure as on every walk: no engine of the game is
 * attached and nothing is in the way. Round the figure the spatial index shows the metre cell and the ten-metre cell
 * it is in, and the console lists what is in each. It begins three metres up in the town, facing north, unless
 * {@code -Dbench.at=x,z,yaw,height} says where.
 */
public final class TownWalk {

    private TownWalk() {
    }

    public static void main(final String[] args) throws IOException {
        new Walk("Melon town: a square kilometre of high-rise flats, and the spatial index's cells round the figure",
                TownPlace::new, new Flying((x, z) -> 0, "4.5,-424.5,0,3")).run();
    }
}
