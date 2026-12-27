package melons.innocent.core.gauges;

import java.util.ArrayList;
import java.util.List;
import java.util.function.LongSupplier;

/**
 * The gauges of a run, task by task, in the order the tasks were first asked for: so that what is slow is found by
 * reading a line a task, and not by searching. Each task's gauges are fed from whatever thread does it; all are read
 * together, from any thread, each task in its line, and emptied, how much is said a second going by the time gone
 * since they were read before, as the clock it is handed tells it.
 */
public final class Gauges {

    private static final double BILLION = 1e9;

    private final LongSupplier clock;
    private final List<Task> tasks = new ArrayList<>();
    private long before;

    /** Gauges going by {@code clock}, a count of thousand-millionths of a second. */
    public Gauges(final LongSupplier clock) {
        this.clock = clock;
        this.before = clock.getAsLong();
    }

    /** Gauges going by the machine's own clock. */
    public Gauges() {
        this(System::nanoTime);
    }

    /** The task called {@code name}: the one there is, or, the first time it is asked for, a new one, last. */
    public synchronized Task task(final String name) {
        for (final Task task : tasks) {
            if (task.name().equals(name)) {
                return task;
            }
        }
        final Task made = new Task(name);
        tasks.add(made);
        return made;
    }

    /** Every task fed since the gauges were last read, a line each, in their order; and every gauge emptied. */
    public List<String> said() {
        return read().said();
    }

    /** Every gauge fed since they were last read, task by task in their order; and every one emptied. */
    public synchronized Measures read() {
        final long now = clock.getAsLong();
        final double seconds = (now - before) / BILLION;
        before = now;
        return new Measures(tasks.stream().flatMap(task -> task.read(seconds).stream()).toList());
    }
}
