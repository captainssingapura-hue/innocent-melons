package melons.innocent.workspace.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

/**
 * A layout as lines of text, to be kept in a file and read again. A window is a line, {@code window}, with where it
 * stands if that is known ({@code window 40 60 800 600}), and its room after it. A split is {@code across} or
 * {@code down} and its share, and its two rooms after it. A pane is {@code pane}, how many tabs it has and the number
 * of the one shown, and a line for each tab, {@code tab} and its name.
 *
 * @param lines the lines
 */
public record Written(List<String> lines) {

    private static final String BEGINS = "layout 1";
    private static final String WINDOW = "window";
    private static final String ACROSS = "across";
    private static final String DOWN = "down";
    private static final String PANE = "pane";
    private static final String TAB = "tab ";

    public Written {
        lines = List.copyOf(lines);
    }

    /** {@code layout}, written. */
    public Written(final Layout layout) {
        this(new Writing().written(layout));
    }

    /** The layout they say; nothing, where they do not say one. */
    public Optional<Layout> layout() {
        final Deque<String> left = new ArrayDeque<>(lines);
        try {
            if (!BEGINS.equals(left.pop())) {
                return Optional.empty();
            }
            final List<Framed> windows = new ArrayList<>();
            while (!left.isEmpty()) {
                windows.add(window(left));
            }
            return Optional.of(new Layout(windows));
        } catch (final RuntimeException unread) {
            // cut short, or not a layout: as nothing kept, and whoever asked opens the usual way
            return Optional.empty();
        }
    }

    private Framed window(final Deque<String> left) {
        final List<String> words = words(left.pop());
        if (!WINDOW.equals(words.getFirst())) {
            throw new IllegalArgumentException("a window comes next, not " + words);
        }
        final Optional<Stand> stand = words.size() == 1 ? Optional.empty() : Optional.of(new Stand(number(words, 1),
                number(words, 2), number(words, 3), number(words, 4)));
        return new Framed(room(left), stand);
    }

    private Room room(final Deque<String> left) {
        final List<String> words = words(left.pop());
        return switch (words.getFirst()) {
            case ACROSS, DOWN -> new Split(ACROSS.equals(words.getFirst()), Double.parseDouble(words.get(1)),
                    room(left), room(left));
            case PANE -> {
                final List<String> tabs = new ArrayList<>();
                for (int tab = 0; tab < number(words, 1); tab++) {
                    final String line = left.pop();
                    if (!line.startsWith(TAB)) {
                        throw new IllegalArgumentException("a tab comes next, not " + line);
                    }
                    tabs.add(line.substring(TAB.length()));
                }
                yield new Pane(tabs, number(words, 2));
            }
            default -> throw new IllegalArgumentException("a room comes next, not " + words);
        };
    }

    private int number(final List<String> words, final int at) {
        return Integer.parseInt(words.get(at));
    }

    /** The words of a line, parted by spaces. */
    private List<String> words(final String line) {
        final List<String> words = new ArrayList<>();
        int from = 0;
        for (int space = line.indexOf(' '); space >= 0; space = line.indexOf(' ', from)) {
            words.add(line.substring(from, space));
            from = space + 1;
        }
        words.add(line.substring(from));
        return words;
    }

    /** A layout being written, line after line. */
    private static final class Writing {

        private final List<String> lines = new ArrayList<>(List.of(BEGINS));

        private List<String> written(final Layout layout) {
            layout.windows().forEach(window -> {
                lines.add(WINDOW + window.stand().map(at -> " " + at.x() + " " + at.y() + " " + at.width() + " "
                        + at.height()).orElse(""));
                room(window.room());
            });
            return lines;
        }

        private void room(final Room room) {
            switch (room) {
                case Pane pane -> {
                    lines.add(PANE + " " + pane.tabs().size() + " " + pane.shown());
                    pane.tabs().forEach(tab -> lines.add(TAB + tab));
                }
                case Split split -> {
                    lines.add((split.across() ? ACROSS : DOWN) + " " + split.share());
                    room(split.first());
                    room(split.second());
                }
            }
        }
    }
}
