package melons.innocent.powertrain.alone;

import melons.innocent.powertrain.gearing.Gearboxes;
import melons.innocent.powertrain.gearing.Powertrain;

/**
 * An engine and the gearbox behind it, as all that drives something: how they run, and what is heard of them. What is
 * driven takes any of these, and is no different for it.
 *
 * @param engine how the engine runs and is heard
 * @param box    the gearbox, which must be able to take what the engine gives
 * @param <S>    what the engine's voice keeps between steps
 */
public record PowerUnit<S>(EngineRuns<S> engine, Gearboxes box) {

    public PowerUnit {
        new Powertrain(engine.motor(), engine.brake(), box);
    }

    /** They as figures. */
    public Powertrain powertrain() {
        return new Powertrain(engine.motor(), engine.brake(), box);
    }

    /** The same engine with {@code other} behind it. */
    public PowerUnit<S> with(final Gearboxes other) {
        return new PowerUnit<>(engine, other);
    }
}
