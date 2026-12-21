package melons.innocent.quality;

import com.homing_labs.cq.core.def.lang.JavaLang;
import com.homing_labs.cq.enforcer.def.Enforcer;
import com.homing_labs.cq.enforcer.def.Findings;
import com.homing_labs.cq.enforcer.def.Result;
import com.homing_labs.cq.lang.java.unit.JavaUnit;
import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.classfile.ClassFile;
import java.lang.classfile.constantpool.MemberRefEntry;
import java.lang.classfile.constantpool.PoolEntry;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Checks {@link NoRegexes} on a Java unit, by what its top-level class and those nested in it call, as they are
 * compiled: a call, or a method handed on by its name. So what a comment or a text says is not mistaken for one, and
 * nor is another class's method of the same name.
 */
public record NoRegexesEnforcer() implements Enforcer<JavaLang, NoRegexes, JavaUnit>, StatelessFunctionalObject {

    private static final String STRING = "java/lang/String";
    private static final String REGEX = "java/util/regex/";
    private static final String SCANNER = "java/util/Scanner";
    private static final List<String> BY_ONE = List.of("matches", "replaceAll", "replaceFirst", "split",
            "splitWithDelimiters");

    @Override
    public Result<JavaLang, NoRegexes> check(final JavaUnit unit) {
        return new Result<>(new Findings<>(Arrays.stream(unit.type().getNestMembers()).flatMap(this::used).collect(
                Collectors.toSet())));
    }

    private Stream<RegexUsed> used(final Class<?> type) {
        return StreamSupport.stream(ClassFile.of().parse(compiled(type)).constantPool().spliterator(), false).flatMap(
                entry -> used(entry).stream()).map(what -> new RegexUsed(type.getName(), what));
    }

    /** What of Java's an entry names that goes by a regex, if it does. */
    private Optional<String> used(final PoolEntry entry) {
        if (!(entry instanceof MemberRefEntry member)) {
            return Optional.empty();
        }
        final String owner = member.owner().asInternalName();
        final String name = member.name().stringValue();
        final boolean regex = owner.startsWith(REGEX) || owner.equals(SCANNER) || owner.equals(STRING) && BY_ONE
                .contains(name);
        return regex ? Optional.of(owner.substring(owner.lastIndexOf('/') + 1) + "::" + name) : Optional.empty();
    }

    private byte[] compiled(final Class<?> type) {
        final String file = type.getName().substring(type.getName().lastIndexOf('.') + 1) + ".class";
        try (InputStream in = type.getResourceAsStream(file)) {
            if (in == null) {
                throw new IllegalStateException(type.getName() + " cannot be read as it is compiled");
            }
            return in.readAllBytes();
        } catch (final IOException failed) {
            throw new UncheckedIOException(type.getName() + " cannot be read as it is compiled", failed);
        }
    }
}
