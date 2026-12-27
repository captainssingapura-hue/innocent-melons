package melons.innocent.core.gauges;

/**
 * One measure of a task: each time it is fed, a value (most often how long something took, in thousandths of a
 * second, or how much of something there was), kept as how many, their sum and the largest, until it is read, which
 * empties it. Fed from the thread that does the task and read from another, each of its doings one at a time, so no
 * value is lost between two readings nor read twice.
 *
 * <p>It is said by its words, a format with up to five figures in it, each a string: the mean ({@code %1$s}), the
 * largest ({@code %2$s}), the sum ({@code %3$s}), how many a second ({@code %4$s}) and the sum a second
 * ({@code %5$s}): {@code "a tick %1$s ms (%2$s at most)"}, {@code "%1$s ms in hand"}, {@code "ran dry %3$s times"}.
 */
public final class Gauge {

    private final String name;
    private final String words;
    private long count;
    private double total;
    private double most;

    /** A gauge said by {@code words}. */
    public Gauge(final String words) {
        this(words, words);
    }

    /** A gauge of what is called {@code name}, said by {@code words}. */
    public Gauge(final String name, final String words) {
        this.name = name;
        this.words = words;
    }

    /** What it measures, in a word or two; what it is said by, where it was given no name. */
    public String name() {
        return name;
    }

    /** What it is said by. */
    public String words() {
        return words;
    }

    /** {@code value} added to what it has had since it was last read. */
    public synchronized void fed(final double value) {
        if (count == 0 || value > most) {
            most = value;
        }
        count++;
        total += value;
    }

    /** What it has had since it was last read; and it is emptied. */
    public synchronized Reading read() {
        final Reading reading = new Reading(count, total, most);
        count = 0;
        total = 0;
        most = 0;
        return reading;
    }
}
