package melons.innocent.frame.driveline;

import melons.innocent.parts.core.Flange;
import melons.innocent.powertrain.petrol.ExhaustManifold;
import melons.innocent.powertrain.petrol.ExhaustPorts;
import melons.innocent.powertrain.petrol.ManifoldSize;

/**
 * The exhaust manifolds of an engine in a frame, each ending where the pipe down from it begins.
 *
 * @param engine the engine, where it is
 * @param size   how big they are
 * @param end    where they end
 */
record Manifolds(EngineInFrame engine, ManifoldSize size, ManifoldEnd end) {

    /** What the pipe down from {@code bank}'s is bolted to: on the side that bank's ports are. */
    Flange flange(final int bank) {
        final double port = engine.carrying().at(new ExhaustPorts(engine.engine()).of(bank).getFirst().at()).x();
        return end.flange(Math.signum(port), engine.frame().ground());
    }

    /** {@code bank}'s, from nought. */
    ExhaustManifold of(final int bank) {
        return new ExhaustManifold(engine.carrying(), engine.engine(), bank, size, flange(bank));
    }
}
