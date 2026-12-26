package melons.innocent.quality.departments;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/** The uses that were there before the rule, a line each, in the list beside this. Each is to be worked off. */
record LetOff() {

    private static final String LIST = "uses-before-the-rule.txt";

    List<String> lines() {
        try (InputStream in = Objects.requireNonNull(LetOff.class.getResourceAsStream(LIST), LIST)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().map(String::strip).filter(line ->
                    !line.isEmpty() && !line.startsWith("#")).toList();
        } catch (final IOException failed) {
            throw new UncheckedIOException("the list could not be read: " + LIST, failed);
        }
    }
}
