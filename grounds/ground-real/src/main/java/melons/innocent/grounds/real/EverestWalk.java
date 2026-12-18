package melons.innocent.grounds.real;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.grounds.walk.LandPlace;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.testkit.umbrella.AtWork;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * The walk over Mount Everest: {@code mvn -pl ground-real exec:java}. It begins in the air south-west of the summit,
 * over the Khumbu glacier, looking toward it. The elevation files must be in the cache first:
 * {@code -Dground.main=Fetch} fetches them.
 */
public final class EverestWalk {

    private EverestWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Everest everest = new Everest();
        final Stacked land = everest.land();
        final InScene setting = new InScene(land.scene(), false);
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final OverTheSea below = new OverTheSea(new Underneath(setting, -30_000), everest.heights().base());
        new Walk("Mount Everest, from real elevation data", (card, look) -> new LandPlace(card, look, land,
                Optional.of(walking), everest.said()), new AtWork(setting, walking, scene -> { }).told(new Flying(
                below, "-7000,-7000,45,600", new KeptOut(setting), walking))).run();
    }
}
