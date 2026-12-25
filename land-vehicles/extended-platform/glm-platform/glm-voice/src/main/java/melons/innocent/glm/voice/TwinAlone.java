package melons.innocent.glm.voice;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.alone.EngineAlone;
import melons.innocent.extended.alone.Gone;
import melons.innocent.extended.running.Motor;
import melons.innocent.extended.running.Pulling;
import melons.innocent.extended.running.Retarder;
import melons.innocent.extended.running.Starter;
import melons.innocent.extended.travel.Posture;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Assembly;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.PartAt;
import melons.innocent.glm.engine.EngineInternals;
import melons.innocent.glm.existences.MotorcycleParts;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.PistonState;
import melons.innocent.sound.voices.PistonVoice;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.stream.DoubleStream;

/**
 * The GLM motorcycle's twin by itself: its parts as the range has them but its final drive's belt and rear pulley,
 * which are the motorcycle's, turning as its crank does; and heard through the motorcycle's own pipes ({@link
 * TwinVoice}). Its timing chains are drawn where they were made, only their sprockets turning, and its gearbox in
 * neutral.
 *
 * <p>Claude's estimates, all of how it runs: how hard it pulls, 140 newton metres at the most as the motorcycle's ride
 * has it, and 100 kilowatts, as big twins of its size have; and what it takes to turn over, how hard it is to speed up
 * and what starts it.
 */
public final class TwinAlone implements EngineAlone<PistonState> {

    private static final double RAISED = 45;
    /** Turned so far, whatever turns with the crank is not where it was at rest. */
    private static final double[] TRIED = {37, 200, 411};
    private static final int CELLS = 4;

    private final TwinVoice voice = new TwinVoice();
    private final EngineInternals inside = new EngineInternals(voice.figures());
    private final Part block;
    private final Assembled built;
    private final List<PartAt> moving;
    private final Motor motor = new Motor("V2", new Pulling(List.of(new Pulling.At(1_100, 85), new Pulling.At(2_500,
            110), new Pulling.At(4_000, 126), new Pulling.At(6_250, 140), new Pulling.At(7_750, 124), new Pulling.At(
            9_500, 92))), 1_100, 9_500, 8, 0.0012, 0.04, new Starter(45, 500, 300));

    /** It, closed in by its covers. */
    public TwinAlone() {
        final var platform = inside.platform(true);
        this.block = platform.root();
        final Map<PartAt, Vec3> own = new LinkedHashMap<>(new Assembly(platform).assembled().placed());
        own.keySet().removeIf(p -> p.part().is(new MotorcycleParts.RearPulley())
                || p.part().is(new MotorcycleParts.DriveBelt()));
        this.built = new Assembled(own, List.of(), List.of());
        this.moving = built.placed().keySet().stream().filter(p -> DoubleStream.of(TRIED)
                .anyMatch(t -> !same(inside.moved(p.part(), t), inside.moved(p.part(), 0)))).toList();
    }

    @Override
    public String title() {
        return "The motorcycle's twin";
    }

    @Override
    public Assembled built() {
        return built;
    }

    @Override
    public double raised() {
        return RAISED;
    }

    @Override
    public boolean closing(final Part part) {
        return part == block || inside.cast(part) || inside.cover(part);
    }

    /** It has no brake of its own to be on. */
    @Override
    public Posture turned(final double degrees, final double braking) {
        final Map<String, Posture.Placed> all = new LinkedHashMap<>();
        moving.forEach(p -> all.put(p.said(), new Gone(built.at(p), inside.moved(p.part(), degrees)).placed()));
        return new Posture(all);
    }

    @Override
    public Motor motor() {
        return motor;
    }

    @Override
    public Optional<Retarder> brake() {
        return Optional.empty();
    }

    @Override
    public OptionalDouble boost(final EngineFacts facts) {
        return OptionalDouble.empty();
    }

    @Override
    public PistonSpec spec() {
        return voice.spec();
    }

    @Override
    public PistonVoice voice(final long seed) {
        return voice.voice(seed);
    }

    private boolean same(final Mat4 one, final Mat4 other) {
        for (int r = 0; r < CELLS; r++) {
            for (int c = 0; c < CELLS; c++) {
                if (Math.abs(one.at(r, c) - other.at(r, c)) > 1e-9) {
                    return false;
                }
            }
        }
        return true;
    }
}
