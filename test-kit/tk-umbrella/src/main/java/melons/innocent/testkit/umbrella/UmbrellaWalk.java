package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.flight.Flying;
import melons.innocent.testkit.BaseMap;
import melons.innocent.testkit.TestKit;

import java.io.IOException;
import java.util.List;

/**
 * The bench opened: the figure flies about what is worked on, which is chosen in the walk's window.
 * {@code -Dumbrella.subject=2} begins with the second, {@code -Dumbrella.turned=30} with it turned so many degrees, and
 * {@code -Dumbrella.shown=4} with the spaces and how far each thing reaches shown.
 */
public final class UmbrellaWalk {

    private UmbrellaWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final List<Subject> subjects = new Subjects().all();
        new TestKit("The bench for umbrella objects: what the engine sees", new BaseMap())
                .with((card, laid) -> new UmbrellaPlace(card, laid, subjects))
                .walked(new Flying((x, z) -> 0, "0,-9,0,1"));
    }
}
