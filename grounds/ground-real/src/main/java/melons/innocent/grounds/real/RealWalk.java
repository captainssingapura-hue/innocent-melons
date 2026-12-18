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
 * The walk over a place of the Earth: {@code mvn -pl ground-real exec:java} is Mount Everest, and
 * {@code -Dreal.place=aotai} the Ao-Tai ridge of the Qinling. It begins in the air south-west of the highest point,
 * looking toward it. The elevation files must be in the cache first:
 * {@code -Dground.main=Fetch} fetches them.
 */
public final class RealWalk {

    private RealWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final RealLand everest = new RealLand();
        final Stacked land = everest.land();
        final InScene setting = new InScene(land.scene(), false);
        final Engines walking = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final OverTheSea below = new OverTheSea(new Underneath(setting, -30_000), everest.heights().base());
        new Walk(everest.place().name() + ", from real elevation data", (card, look) -> new LandPlace(card, look, land,
                Optional.of(walking), everest.said()), new AtWork(setting, walking, scene -> { }).told(new Flying(
                below, new Start(everest).at(), new KeptOut(setting), walking))).run();
    }
}
