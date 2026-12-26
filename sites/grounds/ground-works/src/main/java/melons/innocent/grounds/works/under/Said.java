package melons.innocent.grounds.works.under;

import java.util.ArrayList;
import java.util.List;

/**
 * A line of what is written, read once from its beginning to its end: a word at a time, a number, or all that is left
 * of it. What is not there as it is asked for is refused, and the line told.
 */
final class Said {

    private final String line;
    private int at;

    Said(final String line) {
        this.line = line;
    }

    /** Whether anything is left of it. */
    boolean more() {
        while (at < line.length() && apart(line.charAt(at))) {
            at++;
        }
        return at < line.length();
    }

    /** The next word. */
    String word() {
        if (!more()) {
            throw new IllegalArgumentException("something more is to be said: " + line);
        }
        final int from = at;
        while (at < line.length() && !apart(line.charAt(at))) {
            at++;
        }
        return line.substring(from, at);
    }

    /** The next word, a number. */
    double number() {
        final String word = word();
        try {
            return Double.parseDouble(word);
        } catch (final NumberFormatException none) {
            throw new IllegalArgumentException("a number, and not " + word + ": " + line, none);
        }
    }

    /** All that is left, numbers. */
    List<Double> numbers() {
        final List<Double> numbers = new ArrayList<>();
        while (more()) {
            numbers.add(number());
        }
        return numbers;
    }

    /** All that is left, as it is written: a name may be of several words. */
    String rest() {
        final String first = word();
        final String rest = first + line.substring(at);
        at = line.length();
        return rest.stripTrailing();
    }

    /** The next word, which is one side or the other: whether it is the right. */
    boolean right() {
        final String word = word();
        if (!word.equals("right") && !word.equals("left")) {
            throw new IllegalArgumentException("left or right, and not " + word + ": " + line);
        }
        return word.equals("right");
    }

    /** A part of something: from where, to where, and of what. */
    Part part() {
        final double from = number();
        final double to = number();
        return new Part(rest(), from, to);
    }

    /** How a side goes: so steep and so far out. */
    Sides.Side side() {
        final double steep = number();
        return new Sides.Side(steep, number());
    }

    /** That nothing is left of it. */
    void ended() {
        if (more()) {
            throw new IllegalArgumentException("no more is to be said than that, and there is " + line.substring(at)
                    + ": " + line);
        }
    }

    private boolean apart(final char one) {
        return one == ' ' || one == '\t';
    }

    @Override
    public String toString() {
        return line;
    }
}
