package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.plants.mocks.PlantSheet;
import melons.innocent.grounds.core.Relief;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.function.BiFunction;
import java.util.function.DoubleBinaryOperator;

/**
 * One square of the ground near the eye and what grows low on it: nothing on the card until it has been worked out, and
 * then as it was last worked out until it is again. On the card's thread, but for the working out.
 */
final class LowSquare implements AutoCloseable {

    /** How large one is each way, in centimetres. */
    static final double SIZE = 10_000;

    /** Which square of the ground one is. */
    record At(int column, int row) {
    }

    private final At at;
    private final double up;
    private final Map<Growing, Copies> copies = new EnumMap<>(Growing.class);
    private Optional<Future<Map<Growing, List<Mat4>>>> working = Optional.empty();
    private boolean current;
    /** Whether the land was covered otherwise since the working out began. */
    private boolean overtaken;

    /** The square {@code at}, where {@code high} says the land is. */
    LowSquare(final At at, final DoubleBinaryOperator high) {
        this.at = at;
        this.up = high.applyAsDouble(across(), along());
    }

    At at() {
        return at;
    }

    /** Where its middle is, across. */
    double across() {
        return (at.column() + 0.5) * SIZE;
    }

    /** Where its middle is, along. */
    double along() {
        return (at.row() + 0.5) * SIZE;
    }

    /** Whether a spot is of it and not of the next. */
    boolean has(final Spot foot) {
        return Math.floor(foot.across() / SIZE) == at.column() && Math.floor(foot.along() / SIZE) == at.row();
    }

    /** A box over all of {@code land} that any patch of it is on, or measured from. */
    Bounds box(final Relief land) {
        final double aside = SIZE / 2 + 2 * PlantSheet.Crop.ASIDE;
        return new Bounds(new Spot(across() - aside, -land.side(), along() - aside), new Spot(across() + aside, land
                .side(), along() + aside));
    }

    /** How far the eye is from it, over the ground and up from its middle. */
    double away(final Vec3 eye) {
        final double x = Math.max(0, Math.abs(eye.x() - across()) - SIZE / 2);
        final double z = Math.max(0, Math.abs(eye.z() - along()) - SIZE / 2);
        // its land is not level: what it may rise or fall by a side is nothing the eye is over
        return Math.hypot(Math.hypot(x, z), Math.max(0, Math.abs(eye.y() - up) - SIZE / 2));
    }

    /** Whether any of it may be before the camera, and not all of it behind. */
    boolean before(final Camera camera) {
        return new Vec3(across(), up, along()).minus(camera.eye()).dot(camera.ahead()) > -SIZE;
    }

    /** What of it is on the card. */
    Map<Growing, Copies> copies() {
        return copies;
    }

    /** Has what is on the card for it be of a land that is covered otherwise now. */
    void stale() {
        current = false;
        overtaken = working.isPresent();
    }

    /** Whether it is still to be put on the card as the land is covered now. */
    boolean wanted() {
        return !current;
    }

    boolean busy() {
        return working.isPresent();
    }

    boolean idle() {
        return working.isEmpty();
    }

    boolean done() {
        return working.filter(Future::isDone).isPresent();
    }

    /** Has {@code placing} say on another thread where everything on it lies. */
    void begun(final ExecutorService worker, final Callable<Map<Growing, List<Mat4>>> placing) {
        overtaken = false;
        working = Optional.of(worker.submit(placing));
    }

    /** What was worked out put on the card by {@code putting}, in place of what was there. */
    void put(final BiFunction<Growing, List<Mat4>, Copies> putting) {
        final Map<Growing, List<Mat4>> placed = had(working.orElseThrow());
        working = Optional.empty();
        current = !overtaken;
        copies.values().forEach(Copies::close);
        copies.clear();
        placed.forEach((sort, all) -> copies.put(sort, putting.apply(sort, all)));
    }

    private Map<Growing, List<Mat4>> had(final Future<Map<Growing, List<Mat4>>> done) {
        try {
            return done.get();
        } catch (final InterruptedException stopped) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("stopped while low plants were worked out", stopped);
        } catch (final ExecutionException failed) {
            throw new IllegalStateException("what grows low could not be worked out", failed.getCause());
        }
    }

    @Override
    public void close() {
        working.ifPresent(one -> one.cancel(false));
        copies.values().forEach(Copies::close);
        copies.clear();
    }
}
