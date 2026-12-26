package melons.innocent.math.exactness;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.CodeElement;
import java.lang.classfile.MethodModel;
import java.lang.classfile.instruction.InvokeDynamicInstruction;
import java.lang.classfile.instruction.InvokeInstruction;
import java.lang.constant.ConstantDesc;
import java.lang.constant.DirectMethodHandleDesc;
import java.net.URISyntaxException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Finds what in a module's compiled code need not come out the same on every machine, or every time: the trigonometry
 * and powers of {@link Math}, which may differ in their last digit where {@link StrictMath}'s may not; a stream's sum
 * of doubles, whose order is nobody's promise; the maps and sets that are gone through in another order each run; and
 * chance. What is worked out by such code and only looked at may well use them; what must be the same may not.
 */
public record Inexact() implements StatelessFunctionalObject {

    private static final Set<String> ORDERLESS = Set.of("of", "copyOf", "ofEntries");
    /** What is not exact, by the class it is called on. */
    private static final Map<String, Set<String>> CALLS = Map.of(
            "java/lang/Math", Set.of("sin", "cos", "tan", "asin", "acos", "atan", "atan2", "sinh", "cosh", "tanh",
                    "exp", "expm1", "log", "log10", "log1p", "pow", "hypot", "cbrt", "random"),
            "java/util/stream/DoubleStream", Set.of("sum", "average", "summaryStatistics"),
            "java/util/stream/Collectors", Set.of("summingDouble", "averagingDouble", "summarizingDouble",
                    "toUnmodifiableSet", "toUnmodifiableMap"),
            "java/util/Map", ORDERLESS,
            "java/util/Set", ORDERLESS,
            "java/util/concurrent/ThreadLocalRandom", Set.of("current"));

    /** Every such call in the module {@code one} of whose classes is given, each as where it is and what it calls. */
    public List<String> in(final Class<?> one) {
        try {
            final Path at = Path.of(one.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (Files.isDirectory(at)) {
                return under(at);
            }
            try (FileSystem jar = FileSystems.newFileSystem(at)) {
                return under(jar.getPath("/"));
            }
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        } catch (final URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    private List<String> under(final Path root) throws IOException {
        final List<String> found = new ArrayList<>();
        try (Stream<Path> files = Files.walk(root)) {
            for (final Path file : files.filter(f -> f.toString().endsWith(".class")).sorted().toList()) {
                found.addAll(in(ClassFile.of().parse(Files.readAllBytes(file))));
            }
        }
        return found;
    }

    private List<String> in(final ClassModel compiled) {
        final List<String> found = new ArrayList<>();
        for (final MethodModel method : compiled.methods()) {
            final String where = compiled.thisClass().asInternalName().replace('/', '.') + "."
                    + method.methodName().stringValue();
            method.code().ifPresent(code -> code.forEach(element -> called(element).forEach(call ->
                    found.add(where + " calls " + call))));
        }
        return found;
    }

    /** What of the inexact {@code element} calls, or names to be called later. */
    private List<String> called(final CodeElement element) {
        final List<String> called = new ArrayList<>();
        if (element instanceof InvokeInstruction call) {
            called.add(call.owner().asInternalName() + "." + call.name().stringValue());
        } else if (element instanceof InvokeDynamicInstruction later) {
            for (final ConstantDesc argument : later.bootstrapArgs()) {
                if (argument instanceof DirectMethodHandleDesc named) {
                    final String owner = named.owner().descriptorString();
                    called.add(owner.substring(1, owner.length() - 1) + "." + named.methodName());
                }
            }
        }
        return called.stream().filter(call -> CALLS.getOrDefault(call.substring(0, call.lastIndexOf('.')), Set.of())
                .contains(call.substring(call.lastIndexOf('.') + 1))).toList();
    }
}
