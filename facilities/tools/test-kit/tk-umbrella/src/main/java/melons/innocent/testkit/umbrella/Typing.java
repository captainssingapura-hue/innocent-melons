package melons.innocent.testkit.umbrella;

import melons.innocent.core.scene.Path;

import java.util.List;
import java.util.Map;

/**
 * A word being typed to something that wants one before it is asked: the name of a floor.
 *
 * @param to   what it is typed to
 * @param word as far as it is typed
 */
record Typing(Path to, String word) {

    private static final int MOST = 6;

    /** With each of the keys {@code pressed} typed after it, or its last letter taken back. */
    Typing typed(final List<String> pressed) {
        final Map<String, String> digits = Map.of("ZERO", "0", "ONE", "1", "TWO", "2", "THREE", "3", "FOUR", "4",
                "FIVE", "5", "SIX", "6", "SEVEN", "7", "EIGHT", "8", "NINE", "9");
        String now = word;
        for (final String key : pressed) {
            if (key.equals("BACKSPACE")) {
                now = now.substring(0, Math.max(0, now.length() - 1));
            } else if (now.length() < MOST) {
                now += key.equals("G") || key.equals("B") ? key : digits.getOrDefault(key, "");
            }
        }
        return new Typing(to, now);
    }
}
