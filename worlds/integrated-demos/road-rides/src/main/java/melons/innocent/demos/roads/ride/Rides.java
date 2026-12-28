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
import melons.innocent.core.driving.balance.Balanced;

/**
 * Rides of the road, for a walk to move: each run the motorcycle set down at rest on the road's middle so far along it
 * as {@code -Dride.at=} says, in metres (200 unless said), to be ridden from the keys, or by the rider from the start
 * where {@code -Dride.rider=true}.
 *
 * @param riding what a ride is made with
 * @param aboard the rider on board
 * @param told   what is told of the machine each step
 * @param below  what lies below, which the camera's eye is kept over
 * @param way    what stands in its way
 */
record Rides(Riding riding, Aboard aboard, Consumer<Balanced> told, Below below,
             InItsWay way) implements Roamer {

    @Override
    public Roaming roaming(final Source source, final Optional<Keeping> keeping, final Skies skies) {
        final double along = Double.parseDouble(System.getProperty("ride.at", "200"));
        return new Ridden(source, keeping, Optional.of(skies), riding, aboard, riding.first(along), told, below,
                way);
    }

    @Override
    public List<String> keys() {
        return List.of("In the card's window, the motorcycle from the keyboard:", "  W: throttle", "  S: brake",
                "  A, D: steer it left and right", "  Space: the back brake", "  E, Q: a gear up and down (manual"
                + " from then on)", "  T: the rider rides it, or gives it back", "  R: set it on the road's middle,"
                + " facing along it", "  V: the view from the rider's own eyes, and back",
                "  Left, Right: look round it; C: back behind", "  mouse: look up or down",
                "  scroll: the camera nearer or further");
    }
}
