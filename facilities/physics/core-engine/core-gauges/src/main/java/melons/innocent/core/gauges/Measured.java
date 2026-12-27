package melons.innocent.core.gauges;

/**
 * One gauge as it was read: whose it is, what it had, and over how long.
 *
 * @param task    the task it is a measure of
 * @param name    what it measures, in a word or two
 * @param words   what it is said by, as {@link Gauge} says
 * @param reading what it had
 * @param seconds how long it was since the reading before
 */
public record Measured(String task, String name, String words, Reading reading, double seconds) {

    /** It in words. */
    public String said() {
        return reading.said(words, seconds);
    }

    /** How many times a second it was fed. */
    public double often() {
        return seconds > 0 ? reading.count() / seconds : reading.count();
    }
}
