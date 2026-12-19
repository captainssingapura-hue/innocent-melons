package melons.innocent.demos.village;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.onfoot.ByTheCore;
import com.example.fxsuite.vulkan.onfoot.OnBlocks;
import melons.innocent.core.motion.Spot;
import melons.innocent.testkit.road.RoadPlace;
import melons.innocent.testkit.road.Roads;

import java.io.IOException;

/**
 * The village walked by the core's walker, with the road works' elevated road standing south of its lake: a trial
 * of the core's world among many things. The village's boxes near the walker are handed to the core as they are
 * on the walk on boxes, and the road's pieces every time with them. It begins a little before the ramp's foot,
 * facing up it toward the village, unless {@code -Dbench.at=} says where.
 */
public final class VillageRoadWalk {

    /** Where the road stands: forty metres to the right of the lane, its spiral some way short of the lake. */
    private static final double ACROSS = 4_000;
    private static final double ALONG = -28_000;

    private VillageRoadWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Roads roads = new Roads(new Spot(ACROSS, 0, ALONG));
        if (System.getProperty("bench.at") == null) {
            System.setProperty("bench.at", roads.start());
        }
        new Walk("A village of melon houses, and an elevated road beside it, walked by the core",
                (card, laid) -> new WithTheRoad(new VillagePlace(card, laid), new RoadPlace(card, laid, roads)),
                new ByTheCore(() -> new OnBlocks(roads.state()))).run();
    }
}
