package melons.innocent.core.offroad;

import melons.innocent.core.free.Body;

import java.util.List;

/**
 * An axle that is one stiff beam with a wheel on each end, or two: where one of them goes up the beam tilts, and its
 * others with it. It is heavy between them too, so what throws one wheel up throws the one opposite down a little. For
 * one tick only, and by one thread.
 */
final class Beam {

    /** How much of what is between its wheels counts as out where they are, in how hard it is to tilt. */
    private static final double BETWEEN = 0.3;

    private final List<Rolling> wheels;
    private final double middle;
    private final double spread;

    /** The one {@code wheels} are on. */
    Beam(final List<Rolling> wheels) {
        this.wheels = List.copyOf(wheels);
        this.middle = wheels.stream().mapToDouble(wheel -> wheel.corner().at().across()).average().orElse(0);
        this.spread = wheels.stream().mapToDouble(wheel -> out(wheel) * out(wheel)).sum();
    }

    /** Whether the wheel at {@code corner} is on it. */
    boolean has(final Corner corner) {
        return wheels.stream().anyMatch(wheel -> wheel.corner().equals(corner));
    }

    /** How far out from its middle a wheel is. */
    private double out(final Rolling wheel) {
        return wheel.corner().at().across() - middle;
    }

    /** How far it tilts, up to the right, for each metre across. */
    double tilts() {
        return wheels.stream().mapToDouble(wheel -> out(wheel) * wheel.up()).sum() / spread;
    }

    /** Its springs pushing the vehicle up and it down, for a step of {@code seconds}. */
    void sprung(final Body body, final double seconds) {
        straightened();
        final double[] up = wheels.stream().mapToDouble(Rolling::up).toArray();
        final double[] rising = wheels.stream().mapToDouble(Rolling::rising).toArray();
        final double[] hands = new double[up.length];
        double over = 0;
        double tilting = 0;
        double heavy = 0;
        double turning = 0;
        for (int k = 0; k < up.length; k++) {
            final Rolling wheel = wheels.get(k);
            final int opposite = up.length - 1 - k;
            hands[k] = wheel.spring(up[opposite], rising[opposite]);
            over += wheel.lifted() - hands[k];
            tilting += (wheel.lifted() - hands[k]) * out(wheel);
            heavy += wheel.corner().heavy() + wheel.corner().beam();
            turning += (wheel.corner().heavy() + BETWEEN * wheel.corner().beam()) * out(wheel) * out(wheel);
        }
        for (int k = 0; k < up.length; k++) {
            wheels.get(k).moved(body, hands[k], over / heavy + tilting / turning * out(wheels.get(k)), seconds);
        }
    }

    /** Its wheels in one line again, where one of them has come to the end of its way before the one beside it. */
    private void straightened() {
        final double up = wheels.stream().mapToDouble(Rolling::up).average().orElse(0);
        final double rising = wheels.stream().mapToDouble(Rolling::rising).average().orElse(0);
        final double tilts = tilts();
        final double tilting = wheels.stream().mapToDouble(wheel -> out(wheel) * wheel.rising()).sum() / spread;
        wheels.forEach(wheel -> wheel.put(up + tilts * out(wheel), rising + tilting * out(wheel)));
    }
}
