package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.testkit.umbrella.AtWork;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * The walk over the base map and round the house on the plateau's rim: {@code mvn -pl ground-works exec:java}. Its
 * groundwork is chosen in the console: piers, a solid block, or not shown. It begins on the plateau, near the house.
 */
public final class WorksWalk {

    private WorksWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Shown shown = new Shown(new Rim().sited());
        final InScene setting = new InScene(shown.scenes().get(shown.first()), false);
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        new Walk("The base map: a basin, a plateau and a river's valley, and a house on the rim on its groundwork",
                (card, look) -> new WorksPlace(card, look, shown, setting, Optional.of(walking)),
                new AtWork(setting, walking, scene -> { }).told(new Flying(new Underneath(setting, -30_000),
                        "640,1225,270,12", new KeptOut(setting), walking))).run();
    }
}
