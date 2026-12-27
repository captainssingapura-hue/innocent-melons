package melons.innocent.core.gauges;

import java.util.ArrayList;
import java.util.List;

/**
 * One task of a run, as its gauges say it: its name, and its gauges in the order they were first asked for. Said in a
 * line, its name and then each gauge that was fed since the line before, parted by semicolons; or not at all, where
 * none was fed, as of a task the run does not do.
 */
public final class Task {

    private final String name;
    private final List<Gauge> gauges = new ArrayList<>();

    /** A task called {@code name}, with no gauges yet. */
    public Task(final String name) {
        this.name = name;
    }

    /** What it is called. */
    public String name() {
        return name;
    }

    /** Its gauge said by {@code words}: the one it has, or, the first time it is asked for, a new one. */
    public Gauge gauge(final String words) {
        return gauge(words, words);
    }

    /** The same, a new one being of what is called {@code name}. */
    public synchronized Gauge gauge(final String name, final String words) {
        for (final Gauge gauge : gauges) {
            if (gauge.words().equals(words)) {
                return gauge;
            }
        }
        final Gauge made = new Gauge(name, words);
        gauges.add(made);
        return made;
    }

    /** Each of its gauges that was fed, read and emptied, over {@code seconds} gone since the reading before. */
    synchronized List<Measured> read(final double seconds) {
        final List<Measured> read = new ArrayList<>();
        for (final Gauge gauge : gauges) {
            final Reading reading = gauge.read();
            if (reading.count() > 0) {
                read.add(new Measured(name, gauge.name(), gauge.words(), reading, seconds));
            }
        }
        return read;
    }
}
