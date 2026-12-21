package melons.innocent.testkit.figures;

import com.example.fxsuite.vulkan.onfoot.ByTheCore;
import com.example.fxsuite.vulkan.onfoot.OnThings;
import melons.innocent.figures.walked.Picked;
import melons.innocent.testkit.BaseMap;
import melons.innocent.testkit.TestKit;
import melons.innocent.testkit.road.RoadPlace;
import melons.innocent.testkit.road.Roads;

import java.io.IOException;

/**
 * The Life unit's robots walked by the core's walker: the shelled robot unless {@code -Dfigure=framed} (or
 * {@code bot}, the walks' own bot of boxes), holding every posture the walking engine says, on the test ground before
 * the road works' ramp, which it may walk up onto the viaduct. Whoever walks with it, as the walk's trials say
 * ({@code -Dbench.test=}: the few, unless said, three bots beside it), is the walks' bot, to be compared with it.
 * Every option of a walk on the core's walker works here: the marches by M or {@code -Dbench.gait=}, the jets, what
 * is in its hands by {@code -Dbench.holds=}, scripts, kept runs and films. It begins a little before the ramp's foot,
 * facing up it, unless {@code -Dbench.at=} says where.
 */
public final class FiguresWalk {

    private FiguresWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Roads roads = new Roads();
        if (System.getProperty("bench.at") == null) {
            System.setProperty("bench.at", roads.start());
        }
        new TestKit("The Life unit's robots walked by the core: on the test ground, before the ramp", new BaseMap())
                .with((card, laid) -> new RoadPlace(card, laid, roads))
                .walked(new ByTheCore(() -> new OnThings(roads.core(), roads.state(), roads),
                        () -> new Picked().figure()));
    }
}
