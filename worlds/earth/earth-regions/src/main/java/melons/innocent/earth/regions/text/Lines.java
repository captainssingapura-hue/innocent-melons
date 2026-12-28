package melons.innocent.earth.regions.text;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.StringTokenizer;

/** The lines of a text, read one after another. Empty ones are passed over. */
final class Lines {

    private final List<String> lines;
    private int next;

    /** Those of {@code text}. */
    Lines(final String text) {
        lines = text.lines().toList();
        pass();
    }

    /** Whether the next line begins so. */
    boolean at(final String begins) {
        return next < lines.size() && lines.get(next).startsWith(begins);
    }

    /** What the next line says after a word it has to begin with. */
    String after(final String word) {
        if (!at(word + ' ')) {
            throw new IllegalArgumentException("no \"" + word.strip() + "\" here");
        }
        final String said = lines.get(next).substring(word.length() + 1);
        next++;
        pass();
        return said;
    }

    /** The words of all the next lines that begin so. */
    List<String> words(final String begins) {
        final List<String> words = new ArrayList<>();
        while (at(begins)) {
            Collections.list(new StringTokenizer(lines.get(next))).forEach(word -> words.add((String) word));
            next++;
            pass();
        }
        return words;
    }

    /** What all the lines that begin with a word say after it, read or not. */
    List<String> saying(final String word) {
        return lines.stream().filter(line -> line.startsWith(word + ' ')).map(line -> line.substring(word.length()
                + 1)).toList();
    }

    /** Whether there is no line more. */
    boolean over() {
        return next == lines.size();
    }

    /** Which line is next, counted from one. */
    int number() {
        return next + 1;
    }

    private void pass() {
        while (next < lines.size() && lines.get(next).isBlank()) {
            next++;
        }
    }
}
