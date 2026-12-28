package melons.innocent.glm.running;

import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.alone.PowerUnit;
import melons.innocent.powertrain.gearing.Gearboxes;

/**
 * What a car comes with to drive it, one of the cars' engines being chosen: the lightest dual clutch behind it, or the
 * automatic behind an engine too strong for that.
 *
 * @param engine the engine
 * @param <S>    what its voice keeps between steps
 */
public record CarUnit<S>(EngineRuns<S> engine) {

    /** It. */
    public PowerUnit<S> unit() {
        return new PowerUnit<>(engine, Gearboxes.DUAL_CLUTCH.fits(engine.motor()) ? Gearboxes.DUAL_CLUTCH
                : Gearboxes.STRONG_EIGHT_SPEED);
    }
}
