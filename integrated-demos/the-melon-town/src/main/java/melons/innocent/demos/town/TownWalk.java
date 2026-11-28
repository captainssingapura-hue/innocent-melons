package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Roving;

import java.io.IOException;

/**
 * Melon town, looked round with a free camera: no engine is attached, nobody is drawn, and nothing is in the way. It
 * begins sixty metres up over the ground a hundred metres south of the town, facing north into it, unless
 * {@code -Dbench.at=x,z,yaw,height} says where.
 */
public final class TownWalk {

    private TownWalk() {
    }

    public static void main(final String[] args) throws IOException {
        new Walk("Melon town: a square kilometre of high-rise flats, its streets and an elevated road",
                TownPlace::new, new Roving("0,-600,0,60")).run();
    }
}
