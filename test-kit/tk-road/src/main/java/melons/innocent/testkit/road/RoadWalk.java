package melons.innocent.testkit.road;

import com.example.fxsuite.vulkan.onfoot.ByTheCore;
import com.example.fxsuite.vulkan.onfoot.OnThings;
import melons.innocent.testkit.BaseMap;
import melons.innocent.testkit.TestKit;

import java.io.IOException;

/**
 * The walk on the road works' elevated road: the core's walker, alone, a few abreast or a crowd as the walk's
 * own options say, on a ramp, a viaduct and a spiral ramp that are objects of the core's world. It begins a
 * little before the ramp's foot, facing up it, unless {@code -Dbench.at=} says where.
 */
public final class RoadWalk {

    private RoadWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Roads roads = new Roads();
        if (System.getProperty("bench.at") == null) {
            System.setProperty("bench.at", roads.start());
        }
        new TestKit("The road works' elevated road, as objects of the core: a ramp, a viaduct and a spiral",
                new BaseMap())
                .with((card, laid) -> new RoadPlace(card, laid, roads))
                .walked(new ByTheCore(() -> new OnThings(roads.core(), roads.state(), roads)));
    }
}
