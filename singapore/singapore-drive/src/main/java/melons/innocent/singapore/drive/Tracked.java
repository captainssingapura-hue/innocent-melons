package melons.innocent.singapore.drive;

import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.singapore.navigator.Fix;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/**
 * A car whose place is told to whoever asks, on any thread: read from it once a frame, on the thread that moves it.
 */
final class Tracked implements Roamer {

    private static final double BILLION = 1e9;
    /** How long a car is watched before its speed is said again, in seconds. */
    private static final double WATCHED = 0.2;

    private final Roamer car;
    private final AtomicReference<Optional<Fix>> last = new AtomicReference<>(Optional.empty());
    private Roaming roaming;
    private Vec3 from;
    private long since;
    private double speed;

    /** {@code car}, tracked. */
    Tracked(final Roamer car) {
        this.car = car;
    }

    @Override
    public Roaming roaming(final Source source, final Optional<Keeping> keeping, final Skies skies) {
        roaming = car.roaming(source, keeping, skies);
        return roaming;
    }

    @Override
    public List<String> keys() {
        return car.keys();
    }

    /** Where it is now, read from it: to be called once a frame, by the thread that moves it. */
    void read() {
        if (roaming == null) {
            return;
        }
        final Vec3 at = roaming.foot(1);
        final long now = System.nanoTime();
        if (from == null) {
            from = at;
            since = now;
        } else if ((now - since) / BILLION >= WATCHED) {
            speed = Math.hypot(at.x() - from.x(), at.z() - from.z()) / ((now - since) / BILLION);
            from = at;
            since = now;
        }
        last.set(Optional.of(new Fix(at.x(), at.z(), at.y(), roaming.yaw(1), speed)));
    }

    /** Where it was last read to be; nothing, before it has been. From any thread. */
    Optional<Fix> last() {
        return last.get();
    }
}
