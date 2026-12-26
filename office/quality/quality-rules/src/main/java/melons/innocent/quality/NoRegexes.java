package melons.innocent.quality;

import com.homing_labs.cq.core.def.Rule;
import com.homing_labs.cq.core.def.lang.JavaLang;

/**
 * {@link KnownWhenWritten} in Java: a class uses no regular expression. That is any of {@code java.util.regex}, the
 * {@code Scanner} that reads by one, and what a {@code String} does by one: {@code matches}, {@code replaceAll},
 * {@code replaceFirst} and {@code split}, which takes a regex however plain a separator it is given.
 */
public record NoRegexes() implements Rule<KnownWhenWritten, JavaLang> {
}
