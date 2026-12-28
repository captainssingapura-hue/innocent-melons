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
import melons.innocent.core.offroad.Rough;

/**
 * Drives off the road, for a walk to move: each run the car set down at rest on the road's line so far along it as
 * {@code -Dride.at=} says, in metres (200 unless said), and as many to the right of it as
 * {@code -Dride.beside=} says (none unless said), on the land there.
 *
 * @param riding the road it is set down on, and the car
 * @param around what is round it
 * @param told   what is told of the car each step
 * @param below  what lies below, which the camera's eye is kept over
 */
record RoughCars(CarRiding riding, Around around, Consumer<Rough> told, Below below) implements Roamer {

    @Override
    public Roaming roaming(final Source source, final Optional<Keeping> keeping, final Skies skies) {
        final double along = Double.parseDouble(System.getProperty("ride.at", "200"));
        final double beside = Double.parseDouble(System.getProperty("ride.beside", "0"));
        return new RoughDriven(source, keeping, Optional.of(skies), new SetDown(riding, around, below, along, beside),
                told);
    }

    @Override
    public List<String> keys() {
        return List.of("In the card's window, the car from the keyboard, on the road or off it:", "  W: throttle",
                "  S: brake; standing, back", "  A, D: steer it left and right", "  Space: the handbrake",
                "  R: set it upright where it is; B: back on the road where it began",
                "  V: the view from the driver's seat, and back", "  Left, Right: look round it,"
                + " or round from the seat; C: ahead again",
                "  mouse: look up or down", "  scroll: the camera nearer or further");
    }
}
