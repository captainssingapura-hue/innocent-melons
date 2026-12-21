package melons.innocent.grounds.works.under;

import java.util.List;
import java.util.Optional;

/**
 * The reading of one groundwork as it is written down, a line to each thing said of it; but for blank lines, and those
 * that begin with a #, which are for whoever reads it.
 *
 * @param kind what kind it is, as it is told in words
 */
record Reading(String kind) {

    List<Said> lines(final String text) {
        return text.lines().map(String::strip).filter(line -> !line.isEmpty() && !line.startsWith("#")).map(Said::new)
                .toList();
    }

    /** What is said of it, which has to be. */
    <T> T had(final Optional<T> said, final String what) {
        return said.orElseThrow(() -> new IllegalArgumentException("nothing is said of " + kind + ": " + what));
    }

    /** What {@code line} says, which is not to have been said before. */
    <T> Optional<T> once(final Optional<T> before, final Said line, final T now) {
        if (before.isPresent()) {
            throw new IllegalArgumentException("said twice of " + kind + ": " + line);
        }
        return Optional.of(now);
    }

    /** That {@code line} is nothing that is said of such a one. */
    IllegalArgumentException refused(final Said line) {
        return new IllegalArgumentException("not said of " + kind + ": " + line);
    }
}
