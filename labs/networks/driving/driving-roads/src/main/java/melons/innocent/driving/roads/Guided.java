package melons.innocent.driving.roads;

import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * A car driven by nobody, for a run that is to be looked at: held to a way and a speed by the keys a driver would
 * press, and over at the way's end or when its time is up. What it is told is told as a script's steps are.
 *
 * @param car     the car
 * @param guide   the way
 * @param speed   how fast, in centimetres a second
 * @param seconds how long, at most
 */
record Guided(Roamer car, Guide guide, double speed, double seconds) implements Roamer {

    @Override
    public Roaming roaming(final Source source, final Optional<Keeping> keeping, final Skies skies) {
        final Driver driver = new Driver(guide, speed, seconds);
        final Roaming roaming = car.roaming(driver, keeping, skies);
        driver.drives(roaming);
        return roaming;
    }

    @Override
    public List<String> keys() {
        return List.of("Driven by itself, to be looked at.");
    }

    /** Who presses the keys. */
    private static final class Driver implements Source {

        private static final double STEPS = 120;
        /** How far the wheel is asked to turn before a key is pressed for it. */
        private static final double TOUCHED = 0.12;

        private final Guide guide;
        private final double speed;
        private final long length;
        private Roaming car;
        private Vec3 before;

        Driver(final Guide guide, final double speed, final double seconds) {
            this.guide = guide;
            this.speed = speed;
            this.length = Math.round(seconds * STEPS);
        }

        void drives(final Roaming roaming) {
            this.car = roaming;
        }

        @Override
        public Step step(final long step, final int left) {
            final Vec3 at = car.foot(1);
            final double going = before == null ? 0 : Math.hypot(at.x() - before.x(), at.z() - before.z()) * STEPS;
            before = at;
            final double wheel = guide.wheel(at.x(), at.z(), car.yaw(1), going);
            final Set<String> held = new HashSet<>();
            final double fit = guide.speed(speed);
            if (going < fit) {
                held.add("W");
            } else if (going > 1.1 * fit) {
                held.add("S");
            }
            if (Math.abs(wheel) > TOUCHED) {
                held.add(wheel > 0 ? "D" : "A");
            }
            return new Step(held, List.of(), 0, 0, false, 0, 0, false);
        }

        @Override
        public boolean over(final long steps) {
            return steps >= length || guide.over();
        }

        @Override
        public long length() {
            return length;
        }

        @Override
        public boolean ends() {
            return true;
        }
    }
}
