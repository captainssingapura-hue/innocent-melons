package melons.innocent.powertrain.gearing;

import java.util.List;

/**
 * A gearbox's gears ahead, first to top, as how many times its first shaft turns to its last one's once.
 *
 * @param ahead they
 */
public record Ladder(List<Double> ahead) {

    public Ladder {
        ahead = List.copyOf(ahead);
        for (int k = 1; k < ahead.size(); k++) {
            if (ahead.get(k) >= ahead.get(k - 1)) {
                throw new IllegalArgumentException("each gear taller than the one before: " + ahead);
            }
        }
        if (ahead.isEmpty() || !(ahead.getLast() > 0)) {
            throw new IllegalArgumentException("gears that turn something: " + ahead);
        }
    }

    /** So many, from the lowest up. */
    public Ladder(final Double... ahead) {
        this(List.of(ahead));
    }

    /** How many there are. */
    public int top() {
        return ahead.size();
    }

    /** Gear {@code gear}'s own, from one up. */
    public double ratio(final int gear) {
        return ahead.get(gear - 1);
    }
}
