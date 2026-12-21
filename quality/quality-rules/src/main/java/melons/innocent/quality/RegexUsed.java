package melons.innocent.quality;

import com.homing_labs.cq.core.def.lang.JavaLang;
import com.homing_labs.cq.enforcer.def.Finding;

/**
 * A regex {@link NoRegexes} found used.
 *
 * @param in   the class it is used in, nested ones by their own names
 * @param what what of Java's that is, as {@code String::split}
 */
public record RegexUsed(String in, String what) implements Finding<JavaLang, NoRegexes> {
}
