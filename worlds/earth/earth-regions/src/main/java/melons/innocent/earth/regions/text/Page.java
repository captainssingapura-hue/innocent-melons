package melons.innocent.earth.regions.text;

import java.util.stream.Stream;

/** Lines written one under another. */
final class Page {

    private static final int WIDE = 100;

    private final StringBuilder text = new StringBuilder();

    /** One line: a word, and what is said of it, which has to fit in that line. */
    void line(final String word, final String said) {
        if (said.indexOf('\n') >= 0 || said.indexOf('\r') >= 0) {
            throw new IllegalArgumentException("more than a line is said: " + said);
        }
        text.append(word).append(' ').append(said).append('\n');
    }

    /** An empty line. */
    void gap() {
        text.append('\n');
    }

    /** Words as many to a line as there is room for, each line with {@code before} before it. */
    void words(final String before, final Stream<String> words) {
        final int[] wide = {0};
        words.forEach(word -> {
            if (wide[0] > 0 && wide[0] + 1 + word.length() > WIDE) {
                text.append('\n');
                wide[0] = 0;
            }
            final String apart = wide[0] == 0 ? before : " ";
            text.append(apart).append(word);
            wide[0] += apart.length() + word.length();
        });
        text.append('\n');
    }

    /** All that is written. */
    String text() {
        return text.toString();
    }
}
