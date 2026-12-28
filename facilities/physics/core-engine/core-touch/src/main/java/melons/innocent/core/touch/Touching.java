package melons.innocent.core.touch;

import com.example.fxsuite.taxonomy.Node;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The table of what comes of two things touching. Not everything is written down: it is asked for the three nodes
 * themselves, then for the branches they are under. The nearest state is looked for first, then the nearest of what is
 * touched, then of what touches; so a line for any tyre on wet mud comes before one for this tyre on any wet ground,
 * and that before one for this tyre on dry mud.
 */
public final class Touching {

    /** The three a line is found by: their types, for each node is one of its type, and all of them hash alike. */
    private record Key(Class<?> touches, Class<?> touched, Class<?> state) {

        private Key(final Node touches, final Node touched, final Node state) {
            this(touches.getClass(), touched.getClass(), state.getClass());
        }
    }

    private final Map<Key, Line> lines = new HashMap<>();
    /** What has been asked for already: a wheel asks for the same over and over, from whichever thread. */
    private final Map<Key, Optional<Line>> found = new ConcurrentHashMap<>();

    /** Of these lines, no two for the same three. */
    public Touching(final List<Line> lines) {
        for (final Line line : lines) {
            final Line other = this.lines.put(new Key(line.touches(), line.touched(), line.state()), line);
            if (other != null) {
                throw new IllegalArgumentException("two lines for " + line.touches().name() + " on " + line.touched()
                        .name() + ", " + line.state().name());
            }
        }
    }

    /** The line that says what comes of it; nothing, where none does. */
    public Optional<Line> line(final Node touches, final Node touched, final Node state) {
        return found.computeIfAbsent(new Key(touches, touched, state), key -> nearest(touches, touched, state));
    }

    private Optional<Line> nearest(final Node touches, final Node touched, final Node state) {
        for (final Node in : state.lineage()) {
            for (final Node on : touched.lineage()) {
                for (final Node with : touches.lineage()) {
                    final Line line = lines.get(new Key(with, on, in));
                    if (line != null) {
                        return Optional.of(line);
                    }
                }
            }
        }
        return Optional.empty();
    }

    /** What comes of it, for whoever cannot go on without: something is wrong with a table that does not say. */
    public Hold hold(final Node touches, final Node touched, final Node state) {
        return line(touches, touched, state).orElseThrow(() -> new IllegalArgumentException("no line for " + touches
                .name() + " on " + touched.name() + ", " + state.name())).hold();
    }
}
