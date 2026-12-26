package melons.innocent.math.exactness;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Runs a program in each of the ways Java may run one: as it will, compiled in haste, never compiled, without the
 * machine's own sines and cosines, and without its wider arithmetic. What comes out the same in all of them hangs on
 * none of them; and each run goes through the unordered in an order of its own.
 */
public record EachWay() implements StatelessFunctionalObject {

    private static final List<String> AS_IT_WILL = List.of();
    private static final List<String> IN_HASTE = List.of("-XX:TieredStopAtLevel=1");
    private static final List<String> NEVER_COMPILED = List.of("-Xint");
    private static final List<String> OWN_MATHS_OFF = List.of("-XX:+UnlockDiagnosticVMOptions",
            "-XX:+IgnoreUnrecognizedVMOptions", "-XX:DisableIntrinsic=_dsin,_dcos,_dtan,_dexp,_dlog,_dlog10,_dpow");
    private static final List<String> NARROW = List.of("-XX:+IgnoreUnrecognizedVMOptions", "-XX:UseAVX=0");

    /** What {@code program}, on this one's class path, says run each way, by how it was run. */
    public Map<String, String> said(final Class<?> program) {
        final Map<String, String> said = new LinkedHashMap<>();
        for (final List<String> way : List.of(AS_IT_WILL, IN_HASTE, NEVER_COMPILED, OWN_MATHS_OFF, NARROW)) {
            said.put(way.isEmpty() ? "as it will" : way.getLast(), run(program, way));
        }
        return said;
    }

    private String run(final Class<?> program, final List<String> way) {
        final List<String> command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", "java")
                .toString()));
        command.addAll(way);
        command.addAll(List.of("-cp", System.getProperty("java.class.path"), program.getName()));
        try {
            final Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            final String said = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
            if (process.waitFor() != 0) {
                throw new IllegalStateException(program.getName() + " run " + way + ": " + said);
            }
            return said;
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
