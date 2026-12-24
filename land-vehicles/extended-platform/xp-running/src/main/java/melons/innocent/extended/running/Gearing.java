package melons.innocent.extended.running;

import java.util.List;

/**
 * An automatic gearbox and what is behind it, as how many times the first shaft of each turns to its last one's once.
 *
 * @param ahead  its gears ahead, first to top
 * @param back   its reverse
 * @param low    the transfer case's low
 * @param last   the axles'
 * @param takes  how long it takes to change, in seconds
 * @param passes how much of what goes in comes out at the wheels, a share of one
 * @param easy   how far over its idle it lets the engine turn before it changes up with the pedal hardly down, in turns
 * a minute: less behind an engine that pulls hard turning slowly
 */
public record Gearing(List<Double> ahead, double back, double low, double last, double takes, double passes,
                      double easy) {

    public Gearing {
        ahead = List.copyOf(ahead);
        for (int k = 1; k < ahead.size(); k++) {
            if (ahead.get(k) >= ahead.get(k - 1)) {
                throw new IllegalArgumentException("each gear taller than the one before: " + ahead);
            }
        }
        if (ahead.isEmpty() || !(ahead.getLast() > 0 && back > 0 && low >= 1 && last > 0 && takes > 0 && passes > 0
                && passes <= 1 && easy > 0)) {
            throw new IllegalArgumentException("gears that turn something: " + ahead);
        }
    }

    /** How many gears it has ahead. */
    public int top() {
        return ahead.size();
    }

    /** Gear {@code gear}'s own: from one up, ahead; minus one, reverse, turning the other way; nought, none. */
    public double ratio(final int gear) {
        return gear == 0 ? 0 : gear < 0 ? -back : ahead.get(gear - 1);
    }

    /** What is behind the gearbox: the axles', and the transfer case's low where that is in. */
    public double behind(final Axles axles) {
        return last * (axles == Axles.LOW ? low : 1);
    }
}
