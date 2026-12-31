package melons.innocent.grounds.kept;

import java.util.ArrayList;
import java.util.List;

/** The lines of a text read one after another, each by the word it has to begin with. */
final class Lines {

    private static final String SPACE = " ";

    private final List<String> all;
    private int at;

    Lines(final String text) {
        this.all = text.lines().toList();
    }

    /** What stands in the next line after its {@code word}. */
    String after(final String word) {
        if (at == all.size() || !all.get(at).startsWith(word + SPACE)) {
            throw new IllegalArgumentException("there is no " + word);
        }
        return all.get(at++).substring(word.length() + 1);
    }

    /** What stands in the next line after its {@code word}, as so many words. */
    List<String> words(final String word, final int many) {
        final List<String> words = new ArrayList<>();
        String rest = after(word);
        for (int to = rest.indexOf(SPACE); to >= 0; to = rest.indexOf(SPACE)) {
            words.add(rest.substring(0, to));
            rest = rest.substring(to + 1);
        }
        words.add(rest);
        if (words.size() != many) {
            throw new IllegalArgumentException("a " + word + " has " + many + " words and not " + words.size());
        }
        return words;
    }

    /** What stands in the next line after its {@code word}, as so many numbers. */
    double[] numbers(final String word, final int many) {
        return words(word, many).stream().mapToDouble(Double::parseDouble).toArray();
    }

    /** What a thing is called, as the next line says between quotes after its {@code word}. */
    String name(final String word) {
        final String quoted = after(word);
        if (quoted.length() < 2 || !quoted.startsWith("\"") || !quoted.endsWith("\"")) {
            throw new IllegalArgumentException("a name stands between quotes");
        }
        return quoted.substring(1, quoted.length() - 1);
    }

    /** How many of something there are, as the next line says after its {@code word}. */
    int many(final String word) {
        final int many = Integer.parseInt(after(word));
        // each takes a line at least, so no text says of more than it has lines
        if (many < 0 || many > all.size()) {
            throw new IllegalArgumentException("there are no " + many + " of " + word);
        }
        return many;
    }

    boolean over() {
        return at == all.size();
    }

    /** Which line was read last, the first being 1. */
    int number() {
        return at;
    }
}
