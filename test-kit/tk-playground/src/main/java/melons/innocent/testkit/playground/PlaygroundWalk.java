package melons.innocent.testkit.playground;

import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import melons.innocent.testkit.BaseMap;
import melons.innocent.testkit.TestKit;

import java.io.IOException;

/**
 * The playground, walked: the figure begins at the first lane, on its feet, and is sent to any other from the walk's
 * window, where the walk engine that has charge of it is chosen too. {@code -Dplay.lane=} begins at the first lane
 * whose name begins so, {@code -Dplay.engine=2} with the second engine, {@code -Dplay.size=40} at that percentage of
 * full size.
 */
public final class PlaygroundWalk {

    private PlaygroundWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Playground playground = new Playground();
        final Engines engines = playground.engines();
        new TestKit("The playground: things to walk over, by the walk engine chosen", new BaseMap())
                .with((card, laid) -> new PlaygroundPlace(card, laid, playground, engines))
                .walked(new Flying((x, z) -> 0, "0,-5,0,1", new KeptOut(playground), engines));
    }
}
