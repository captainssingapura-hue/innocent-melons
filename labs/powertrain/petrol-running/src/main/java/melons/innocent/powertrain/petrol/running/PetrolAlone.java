package melons.innocent.powertrain.petrol.running;

import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.moving.Posture;
import melons.innocent.powertrain.alone.Burning;
import melons.innocent.powertrain.alone.EngineAlone;
import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Retarder;
import melons.innocent.sound.core.Voice;
import melons.innocent.sound.voices.EngineFacts;
import melons.innocent.sound.voices.PistonSpec;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * A petrol engine of the one modular design by itself: its parts as its figures have them, and how it runs.
 *
 * @param <S> what its voice keeps between steps
 */
public final class PetrolAlone<S> implements EngineAlone<S> {

    private final Inside inside;
    private final EngineRuns<S> runs;
    private final Charges charges;

    /** The engine {@code figures} make, running as {@code runs} does. */
    public PetrolAlone(final EngineFigures figures, final EngineRuns<S> runs) {
        this.inside = new Inside(figures);
        this.charges = new Charges(figures, inside.standing());
        this.runs = runs;
    }

    @Override
    public Assembled built() {
        return inside.built();
    }

    @Override
    public double raised() {
        return inside.raised();
    }

    @Override
    public boolean closing(final Part part) {
        return inside.closing(part);
    }

    /** Its own brake, which it has none of, moves nothing. */
    @Override
    public Posture turned(final double degrees, final double braking) {
        return inside.turned(degrees);
    }

    @Override
    public List<Burning> burning(final double degrees) {
        return charges.burning(degrees);
    }

    @Override
    public String title() {
        return runs.title();
    }

    @Override
    public Motor motor() {
        return runs.motor();
    }

    @Override
    public Optional<Retarder> brake() {
        return runs.brake();
    }

    @Override
    public OptionalDouble boost(final EngineFacts facts) {
        return runs.boost(facts);
    }

    @Override
    public PistonSpec spec() {
        return runs.spec();
    }

    @Override
    public Voice<EngineFacts, S> voice(final long seed) {
        return runs.voice(seed);
    }
}
