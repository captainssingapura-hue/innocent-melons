package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import melons.innocent.core.scene.Scene;
import melons.innocent.testkit.BaseMap;
import melons.innocent.testkit.TestKit;

import java.io.IOException;
import java.util.List;

/**
 * The bench opened: the figure goes about what is worked on, which is chosen in the walk's window, as is whether it is
 * on two legs or on four and how big. {@code -Dumbrella.figure=2} begins with the robot dog.
 * {@code -Dumbrella.subject=2} begins with the second, {@code -Dumbrella.turned=30} with it turned so many degrees, and
 * {@code -Dumbrella.shown=4} with the spaces and how far each thing reaches shown.
 */
public final class UmbrellaWalk {

    private UmbrellaWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final List<Subject> subjects = new Subjects().all();
        final InScene setting = new InScene(new Scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        new TestKit("The bench for umbrella objects: what the engine sees", new BaseMap())
                .with((card, laid) -> new UmbrellaPlace(card, laid, subjects, setting, engines))
                .walked(new Flying((x, z) -> 0, "0,-9,0,1", new KeptOut(setting), engines));
    }
}
