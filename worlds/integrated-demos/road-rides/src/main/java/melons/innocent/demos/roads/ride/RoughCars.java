package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

import com.example.fxsuite.vulkan.bench.Panel;
import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Source;
import melons.innocent.core.offroad.Rough;

/**
 * Drives off the road, for a walk to move: each run the car set down at rest where it begins.
 *
 * @param begins   where that is, and the car
 * @param controls what can be set of the car in the console, and read there
 * @param told     what is told of the car each step
 * @param apart    what puts all that moves there of itself as it was at first, and gives what puts it back
 */
record RoughCars(SetDown begins, Controls controls, Consumer<Rough> told, Supplier<Runnable> apart)
        implements Roamer {
    @Override
    public Roamer again() {
        final Controls anew = controls.anew();
        return new RoughCars(begins.on(anew), anew, told, apart);
    }

    @Override
    public Runnable aside() {
        return apart.get();
    }


    @Override
    public Roaming roaming(final Source source, final Optional<Keeping> keeping, final Skies skies) {
        return new RoughDriven(source, keeping, Optional.of(skies), begins, controls, told);
    }

    @Override
    public Panel panel() {
        return controls.panel();
    }

    @Override
    public List<String> keys() {
        return List.of("In the card's window, the car from the keyboard, on the road or off it:", "  W: throttle",
                "  S: brake; standing, back", "  A, D: steer it left and right", "  Space: the handbrake",
                "  R: set it upright where it is; N: on the nearest spot it can be driven on from;"
                        + " B: back where it began",
                "  another vehicle: chosen in the console's Vehicle tab",
                "  V: the view from the driver's seat, and back", "  Left, Right: look round it,"
                + " or round from the seat; C: ahead again",
                "  mouse: look up or down", "  scroll: the camera nearer or further",
                "  Esc, or a controller's menu button: the game stopped, and on again");
    }
}
