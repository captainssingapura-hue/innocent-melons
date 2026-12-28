package melons.innocent.powertrain.petrol.running;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import melons.innocent.sound.voices.EngineFacts;

/**
 * Runs of an engine told what it does step by step, at the sound's 120 steps a second: held steady, swept, the
 * throttle snapped, a gear changed.
 */
record Sweeps() {

    private static final int STEPS = 120;

    /** Held at {@code facts} for {@code seconds}. */
    List<EngineFacts> steady(final EngineFacts facts, final double seconds) {
        return new ArrayList<>(Collections.nCopies((int) Math.round(seconds * STEPS), facts));
    }

    /** From {@code from} to {@code to} evenly over {@code seconds}, the throttle and load held. */
    List<EngineFacts> swept(final double from, final double to, final double throttle, final double load,
                            final double seconds) {
        final int n = (int) Math.round(seconds * STEPS);
        final List<EngineFacts> out = new ArrayList<>();
        for (int s = 0; s < n; s++) {
            out.add(new EngineFacts(from + (to - from) * s / Math.max(1, n - 1), throttle, load));
        }
        return out;
    }

    /**
     * Idle for three seconds; a slow pull from the idle to the limit, the throttle wide open and working flat out;
     * the throttle shut and the overrun back down to idle: twenty seconds.
     */
    List<EngineFacts> pulled(final double idle, final double limit) {
        final List<EngineFacts> out = new ArrayList<>(steady(new EngineFacts(idle), 3));
        out.addAll(swept(idle, limit, 1, 1, 11));
        out.addAll(swept(limit, idle, 0, 0, 6));
        return out;
    }

    /**
     * Everything at once: up from idle, the throttle snapped open and shut, a gear changed at speed so the revs drop
     * at a step, the overrun with its pops, and the limit touched.
     */
    List<EngineFacts> rough(final double idle, final double limit) {
        final List<EngineFacts> out = new ArrayList<>(steady(new EngineFacts(idle), 0.5));
        out.addAll(swept(idle, 0.55 * limit, 1, 1, 2));
        out.addAll(steady(new EngineFacts(0.55 * limit, 0, 0), 0.5));
        out.addAll(steady(new EngineFacts(0.55 * limit, 1, 1), 0.5));
        out.addAll(swept(0.38 * limit, limit, 1, 1, 2));
        out.addAll(steady(new EngineFacts(limit, 1, 1), 0.5));
        out.addAll(swept(limit, idle, 0, 0, 3));
        return out;
    }
}
