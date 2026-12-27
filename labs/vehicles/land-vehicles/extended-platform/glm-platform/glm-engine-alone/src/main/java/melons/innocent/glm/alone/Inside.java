package melons.innocent.glm.alone;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.alone.Gone;
import melons.innocent.extended.travel.Posture;
import melons.innocent.glm.engine.EngineFigures;
import melons.innocent.glm.engine.EngineInternals;
import melons.innocent.glm.existences.MotorcycleParts;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.DoubleStream;

/**
 * An engine's parts by themselves, closed in by its covers, and where each has got to as its crank turns. Its timing
 * chains are drawn where they were made, only their sprockets turning; a twin's gearbox is in neutral, and its final
 * drive's belt and rear pulley, which are the motorcycle's, are left off.
 */
final class Inside {

    /** Turned so far, whatever turns with the crank is not where it was at rest. */
    private static final double[] TRIED = {37, 200, 411};
    private static final int CELLS = 4;
    private static final double CLOSE = 1e-9;
    /** How far over the floor its lowest is put, in centimetres. */
    private static final double CLEAR = 18;

    private final EngineInternals inside;
    private final Part block;
    private final Assembled built;
    private final List<PartAt> moving;
    private final double raised;

    /** Those of the engine {@code figures} make. */
    Inside(final EngineFigures figures) {
        this.inside = new EngineInternals(figures);
        final var platform = inside.platform(true);
        this.block = platform.root();
        final Map<PartAt, Vec3> own = new LinkedHashMap<>(new Assembly(platform).assembled().placed());
        own.keySet().removeIf(p -> p.part().is(new MotorcycleParts.RearPulley())
                || p.part().is(new MotorcycleParts.DriveBelt()));
        this.built = new Assembled(own, List.of(), List.of());
        this.moving = own.keySet().stream().filter(p -> DoubleStream.of(TRIED)
                .anyMatch(t -> !same(inside.moved(p.part(), t), inside.moved(p.part(), 0)))).toList();
        this.raised = Math.ceil(CLEAR - own.entrySet().stream().mapToDouble(e -> e.getValue().y()
                + e.getKey().shape().form().points().stream().mapToDouble(Vec3::y).min().orElse(0)).min()
                .orElseThrow());
    }

    /** They, put together at rest. */
    Assembled built() {
        return built;
    }

    /** How high its crank is for all of it to be over the floor. */
    double raised() {
        return raised;
    }

    /** Whether {@code part} closes the rest in. */
    boolean closing(final Part part) {
        return part == block || inside.cast(part) || inside.cover(part);
    }

    /** Where all that moves has got to, the crank turned {@code degrees} on from rest. */
    Posture turned(final double degrees) {
        final Map<String, Posture.Placed> all = new LinkedHashMap<>();
        moving.forEach(p -> all.put(p.said(), new Gone(built.at(p), inside.moved(p.part(), degrees)).placed()));
        return new Posture(all);
    }

    private boolean same(final Mat4 one, final Mat4 other) {
        for (int r = 0; r < CELLS; r++) {
            for (int c = 0; c < CELLS; c++) {
                if (Math.abs(one.at(r, c) - other.at(r, c)) > CLOSE) {
                    return false;
                }
            }
        }
        return true;
    }
}
