package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.flight.Below;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import melons.innocent.core.driving.four.Gripped;

/**
 * Drives of the road in the GLM car, for a walk to move: each run the car set down at rest on the road's line so far
 * along it as {@code -Dride.at=} says, in metres (200 unless said), to be driven from the keys.
 *
 * @param riding what a drive is made with
 * @param told   what is told of the car each step
 * @param below  what lies below, which the camera's eye is kept over
 * @param way    what stands in its way
 */
record Cars(CarRiding riding, Consumer<Gripped> told, Below below, InItsWay way) implements Roamer {

    @Override
    public Roaming roaming(final Source source, final Optional<Keeping> keeping, final Skies skies) {
        final double along = Double.parseDouble(System.getProperty("ride.at", "200"));
        return new CarDriven(source, keeping, Optional.of(skies), riding, riding.first(along), told, below,
                way);
    }

    @Override
    public List<String> keys() {
        return List.of("In the card's window, the car from the keyboard:", "  W: throttle", "  S: brake",
                "  A, D: steer it left and right", "  Space: the handbrake", "  E, Q: a gear up and down (manual"
                + " from then on)", "  R: set it on the road's middle, facing along it",
                "  V: the view from the driver's seat, and back", "  Left, Right: look round it,"
                + " or round from the seat; C: ahead again",
                "  mouse: look up or down", "  scroll: the camera nearer or further");
    }
}
