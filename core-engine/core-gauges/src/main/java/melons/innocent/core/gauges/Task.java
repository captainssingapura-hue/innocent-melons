package melons.innocent.core.gauges;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
    public synchronized Gauge gauge(final String words) {
        for (final Gauge gauge : gauges) {
            if (gauge.words().equals(words)) {
                return gauge;
            }
        }
        final Gauge made = new Gauge(words);
        gauges.add(made);
        return made;
    }

    /**
     * It in a line, each of its gauges read and emptied, over {@code seconds} gone since the reading before; nothing,
     * where none of them was fed.
     */
    public synchronized Optional<String> said(final double seconds) {
        final List<String> parts = new ArrayList<>();
        for (final Gauge gauge : gauges) {
            final Reading reading = gauge.read();
            if (reading.count() > 0) {
                parts.add(reading.said(gauge.words(), seconds));
            }
        }
        return parts.isEmpty() ? Optional.empty() : Optional.of(name + ": " + String.join("; ", parts));
    }
}
