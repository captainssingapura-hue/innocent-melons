package melons.innocent.quality.gate;

import com.homing_labs.cq.scan.Exemption;
import com.homing_labs.cq.scan.Exemptions;
import melons.innocent.quality.NoRegexes;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/** The classes that used a regex when the rule came, by their names, a line each, in the list beside this. */
record LetOff() implements Exemptions<Object> {

    private static final String LIST = "regexes-before-the-rule.txt";

    @Override
    public Set<Exemption<Object, ?, ?>> exemptions() {
        try (InputStream in = Objects.requireNonNull(LetOff.class.getResourceAsStream(LIST), LIST)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().map(String::strip).filter(line ->
                    !line.isEmpty() && !line.startsWith("#")).map(name -> new Exemption<>(named(name), NoRegexes.class,
                            BeforeTheRule.class)).collect(Collectors.toSet());
        } catch (final IOException failed) {
            throw new UncheckedIOException("the list could not be read: " + LIST, failed);
        }
    }

    /** Most of them are their packages' own, and cannot be named here by their type. */
    @SuppressWarnings("unchecked")
    private Class<Object> named(final String name) {
        try {
            return (Class<Object>) Class.forName(name, false, LetOff.class.getClassLoader());
        } catch (final ClassNotFoundException gone) {
            throw new IllegalStateException("there is no class " + name + " any more: take it off " + LIST, gone);
        }
    }
}
