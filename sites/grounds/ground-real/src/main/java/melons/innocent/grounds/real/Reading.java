package melons.innocent.grounds.real;

import java.util.Optional;

/**
 * What a map answered, being read from one place in it on: each reading passes whatever room is before what it reads,
 * and leaves off after it. A reading that finds something else there gives nothing.
 */
final class Reading {

    private static final String ROOM = " \t\n\u000B\f\r";
    private static final String NUMBER = "0123456789.";
    private static final String LINE_ENDS = "\n\r\u0085\u2028\u2029";

    private final String text;
    private int at;

    Reading(final String text, final int from) {
        this.text = text;
        this.at = from;
    }

    /** Where it has come to. */
    int at() {
        return at;
    }

    /** Whether these come next, one after another; they are passed if so. */
    boolean passes(final String... pieces) {
        for (final String piece : pieces) {
            at = past(ROOM, at);
            if (!text.startsWith(piece, at)) {
                return false;
            }
            at += piece.length();
        }
        return true;
    }

    /** The number that comes next, as it is written: figures and points, and a minus before them or none. */
    Optional<String> number() {
        final int from = past(ROOM, at);
        final int figures = text.startsWith("-", from) ? from + 1 : from;
        final int to = past(NUMBER, figures);
        if (to == figures) {
            return Optional.empty();
        }
        at = to;
        return Optional.of(text.substring(from, to));
    }

    /** What comes next between quotes, its escapes left as they are written; nothing where the quotes never close. */
    Optional<String> quoted() {
        if (!passes("\"")) {
            return Optional.empty();
        }
        final int from = at;
        for (int to = from; to < text.length(); to++) {
            if (text.charAt(to) == '"') {
                at = to + 1;
                return Optional.of(text.substring(from, to));
            }
            if (text.charAt(to) == '\\') {
                to++;
                if (to < text.length() && LINE_ENDS.indexOf(text.charAt(to)) >= 0) {
                    return Optional.empty();
                }
            }
        }
        return Optional.empty();
    }

    /** The first place from {@code from} on that has none of {@code these}. */
    private int past(final String these, final int from) {
        int past = from;
        while (past < text.length() && these.indexOf(text.charAt(past)) >= 0) {
            past++;
        }
        return past;
    }
}
