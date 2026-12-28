package melons.innocent.quality.departments;

import java.nio.file.Path;
import java.util.Locale;

/**
 * The labs, each on a step: a lab may use what is made in the labs on the steps before its own, so that no two are ever
 * built on each other. Two on one step know nothing of each other. The parts are on the first, for whatever is made of
 * parts.
 */
enum Lab {
    PARTS(0), POWERTRAIN(1), LANDSCAPE(2), LIFE(2), MACHINES(3), STRUCTURES(4), VEHICLES(5), NETWORKS(6);

    private final int step;

    Lab(final int step) {
        this.step = step;
    }

    /** Whether the module is its own that is {@code at} this place, from the top. */
    boolean holds(final Path at) {
        return at.startsWith(Path.of("labs", called()));
    }

    /** Whether it is on a step after {@code other}'s. */
    boolean isAfter(final Lab other) {
        return step > other.step;
    }

    /** What it is called: its folder, in the labs'. */
    String called() {
        return name().toLowerCase(Locale.ROOT);
    }
}
