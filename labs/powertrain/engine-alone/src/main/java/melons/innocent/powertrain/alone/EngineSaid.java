package melons.innocent.powertrain.alone;

import melons.innocent.powertrain.running.EngineNow;
import melons.innocent.powertrain.running.Stood;
import melons.innocent.sound.voices.EngineFacts;

/**
 * What an engine says of itself to its voice, wherever it runs: how fast it turns, the throttle as its cylinders get
 * it, how hard it works and how far its own brake is on.
 *
 * @param engine  the engine at a moment
 * @param braking in how many of its cylinders its own brake is on, a share of one
 */
public record EngineSaid(EngineNow engine, double braking) {

    /** Of one on a test stand, or with a gearbox behind it. */
    public EngineSaid(final Stood stood) {
        this(stood.engine(), stood.braking());
    }

    /** That. */
    public EngineFacts facts() {
        return new EngineFacts(Math.max(0, engine.revs()), Math.clamp(engine.fuel(), 0, 1),
                Math.clamp(engine.works(), 0, 1), Math.clamp(braking, 0, 1));
    }
}
