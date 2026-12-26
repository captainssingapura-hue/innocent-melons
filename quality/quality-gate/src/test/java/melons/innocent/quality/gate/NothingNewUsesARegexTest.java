package melons.innocent.quality.gate;

import com.homing_labs.cq.scan.Declaration;
import com.homing_labs.cq.scan.Exemptions;
import com.homing_labs.cq.scan.Gate;
import com.homing_labs.cq.scan.ReactorSources;
import com.homing_labs.cq.scan.ScanResult;
import com.homing_labs.cq.scan.ScannedUnit;
import com.homing_labs.cq.scan.Scanner;
import com.homing_labs.cq.scan.StaleExemption;
import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.quality.KnownWhenWrittenRules;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * All the main code that is built here uses no regex, but for the classes that did when the rule came; and of those,
 * none that has stopped is still let off. Tests are not checked. The rule is checked on what is compiled, so no source
 * is looked for, which would take minutes; and everything is read once for all the tests.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Tag("slow")
class NothingNewUsesARegexTest {

    /** Built by themselves, and not with everything else: their classes are not here to be read. */
    private static final List<String> APART = List.of("beijing", "singapore");

    /** What is checked: everything of ours; and what is let off. */
    private record Checked() implements Declaration, StatelessFunctionalObject {

        @Override
        public List<String> packages() {
            return List.of("melons.innocent", "com.example.fxsuite");
        }

        @Override
        public List<Exemptions<?>> exemptions() {
            return List.of(new LetOff());
        }
    }

    private final ScanResult result = Scanner.INSTANCE.scan(new Checked().and(new KnownWhenWrittenRules()), getClass()
            .getClassLoader());

    @Test
    void nothingNewUsesOne() {
        assertEquals(List.of(), Stream.of(Gate.INSTANCE.nothingChecked(result).stream(), result.units().items().stream()
                .flatMap(this::failures), result.stale().stream().map(StaleExemption::line)).flatMap(lines -> lines)
                .toList());
    }

    @Test
    void everyModuleIsRead() {
        final Set<String> read = result.units().items().stream().map(scanned -> scanned.unit().type().getName())
                .collect(Collectors.toSet());
        assertEquals(List.of(), new ReactorSources(getClass()).sources().stream().filter(sources -> APART.stream()
                .noneMatch(name -> sources.toString().contains(name))).filter(sources -> first(sources).filter(name ->
                        !read.contains(name)).isPresent()).map(Path::toString).toList(),
                "modules the gate is to depend on");
    }

    private Stream<String> failures(final ScannedUnit scanned) {
        return scanned.applied().items().stream().filter(applied -> !applied.complies() && !applied.exempted()).map(
                applied -> scanned.unit().type().getName() + ": " + String.join("; ", applied.lines()));
    }

    /** The first class a module has the source of. */
    private Optional<String> first(final Path sources) {
        try (Stream<Path> files = Files.walk(sources)) {
            return files.filter(file -> file.toString().endsWith(".java") && !file.endsWith("package-info.java")
                    && !file.endsWith("module-info.java")).findFirst().map(file -> sources.relativize(file).toString())
                    .map(name -> name.substring(0, name.length() - ".java".length()).replace('/', '.').replace('\\',
                            '.'));
        } catch (final IOException failed) {
            throw new UncheckedIOException("its sources could not be read: " + sources, failed);
        }
    }
}
