package melons.innocent.grounds.core;

import java.util.ArrayList;
import java.util.List;

/**
 * A name that is words with a space between each two, as whatever is told by where it is has: read back word by word.
 * Two spaces together have an empty word between them, so no name is taken for another; spaces at the end are nothing.
 */
public record Words(String name) {

    /** Its words, in order. */
    public List<String> all() {
        final List<String> words = new ArrayList<>();
        int from = 0;
        for (int space = name.indexOf(' '); space >= 0; space = name.indexOf(' ', from)) {
            words.add(name.substring(from, space));
            from = space + 1;
        }
        words.add(name.substring(from));
        while (!words.isEmpty() && words.getLast().isEmpty()) {
            words.removeLast();
        }
        return words;
    }
}
