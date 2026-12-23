package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.driving.Sampled;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Whoever is at the keys of a run of several in a test, with their eyes open: they walk the figure to a spot, and drive
 * a machine along its lane by holding and letting go the very keys a player has. So a run they make, kept, is a
 * player's run.
 */
final class AtTheKeys implements Source {

    private static final double CM = 100;
    private static final double STEP = 1.0 / Ridable.RATE;
    private static final double TURNS = 4;
    /** How far ahead the road is looked at, in metres and for how fast it goes; and how near is near enough across. */
    private static final double AHEAD = 7;
    private static final double SOON = 0.9;
    private static final double NEAR = 0.25;

    private Step next = new Step();
    private Together run;
    private long steps;

    void at(final Together told) {
        run = told;
    }

    long steps() {
        return steps;
    }

    private void taken(final Step step) {
        next = step;
        run.stepped(STEP);
        steps++;
    }

    void held(final double seconds, final String... keys) {
        for (int k = 0; k < seconds * Ridable.RATE; k++) {
            taken(new Step(Set.of(keys), List.of(), 0, 0, false, 0, 0, false));
        }
    }

    void pressed(final String key) {
        taken(new Step(Set.of(), List.of(key), 0, 0, false, 0, 0, false));
    }

    /** The figure walked to within {@code within} centimetres of a spot; whether it came there. */
    boolean walked(final Vec3 to, final double within) {
        for (int k = 0; k < 30 * Ridable.RATE; k++) {
            final Vec3 feet = run.figure().feet();
            if (Math.hypot(to.x() - feet.x(), to.z() - feet.z()) < within) {
                return true;
            }
            final double toward = Math.toDegrees(Math.atan2(to.x() - feet.x(), to.z() - feet.z()));
            taken(new Step(Set.of("SHIFT", "W"), List.of(), Math.clamp(Math.IEEEremainder(toward - run.figure().flown()
                    .yaw(1), 360), -TURNS, TURNS), 0, false, 0, 0, false));
        }
        return false;
    }

    /**
     * The machine in hand driven along {@code road} from {@code from} metres to {@code to} at {@code fast} metres a
     * second at most, slower in a bend, and braked to a stand there; the furthest it was from its lane's middle, in
     * metres.
     */
    double driven(final Mount mount, final Sampled road, final double from, final double to, final double fast) {
        double along = from;
        double far = 0;
        double heading = mount.heading();
        while (along < to || mount.speed() > 10) {
            along = nearest(road, mount.at(), along);
            final double speed = mount.speed() / CM;
            final Lie soon = road.at(Math.min(road.length(), along + AHEAD + SOON * speed));
            final Vec3 at = mount.at();
            final double toward = Math.toDegrees(Math.atan2(soon.x() - at.x() / CM, soon.z() - at.z() / CM));
            final double off = Math.toRadians(Math.IEEEremainder(toward - mount.heading(), 360));
            final double wanted = 2 * speed * speed * Math.sin(off) / (AHEAD + SOON * speed);
            final double turned = Math.toRadians(Math.IEEEremainder(mount.heading() - heading, 360)) / STEP * speed;
            heading = mount.heading();
            final Set<String> keys = new HashSet<>();
            if (Math.abs(wanted - turned) > NEAR) {
                keys.add(wanted > turned ? "D" : "A");
            }
            final double may = along >= to ? 0 : Math.min(fast, Math.min(bent(road, along, speed), Math.sqrt(0.3 + 2 * 3
                    * Math.max(0, to - along))));
            if (speed < may - 0.5) {
                keys.add("W");
            } else if (speed > may + 0.5 || along >= to) {
                keys.add("S");
            }
            taken(new Step(keys, List.of(), 0, 0, false, 0, 0, false));
            final Lie here = road.at(along);
            far = Math.max(far, Math.hypot(at.x() / CM - here.x(), at.z() / CM - here.z()));
            if (steps > 60L * 30 * Ridable.RATE) {
                throw new IllegalStateException("half an hour at the keys, and " + along + " m along");
            }
        }
        return far;
    }

    /** How fast the bends ahead may be come to, in metres a second. */
    private double bent(final Sampled road, final double along, final double speed) {
        double may = Double.POSITIVE_INFINITY;
        for (double ahead = 0; ahead < 10 + 3 * speed; ahead += 3) {
            final double bend = Math.abs(road.at(Math.min(road.length(), along + ahead)).bend());
            may = Math.min(may, Math.sqrt(2.2 / Math.max(1e-4, bend) + 2 * 2.5 * ahead));
        }
        return may;
    }

    private double nearest(final Sampled road, final Vec3 at, final double from) {
        double best = from;
        double least = Double.POSITIVE_INFINITY;
        for (double along = Math.max(0, from - 1); along < from + 4; along += 0.1) {
            final Lie lie = road.at(Math.min(road.length(), along));
            final double off = Math.hypot(at.x() / CM - lie.x(), at.z() / CM - lie.z());
            if (off < least) {
                least = off;
                best = along;
            }
        }
        return best;
    }

    @Override
    public Step step(final long step, final int left) {
        return next;
    }

    @Override
    public boolean over(final long taken) {
        return false;
    }

    @Override
    public long length() {
        return Long.MAX_VALUE;
    }

    @Override
    public boolean ends() {
        return true;
    }
}
