package melons.innocent.core.gauges;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Every gauge of a run that was fed, read together once: to be shown and logged alike, for a gauge read is emptied, and
 * read again has only what came after.
 *
 * @param all each gauge, task by task
 */
public record Measures(List<Measured> all) {

    public Measures {
        all = List.copyOf(all);
    }

    /** Each task in a line: its name, and what each of its gauges says, parted by semicolons. */
    public List<String> said() {
        final Map<String, List<Measured>> tasks = all.stream().collect(Collectors.groupingBy(Measured::task,
                LinkedHashMap::new, Collectors.toList()));
        return tasks.entrySet().stream().map(task -> task.getKey() + ": " + task.getValue().stream().map(Measured::said)
                .collect(Collectors.joining("; "))).toList();
    }
}
