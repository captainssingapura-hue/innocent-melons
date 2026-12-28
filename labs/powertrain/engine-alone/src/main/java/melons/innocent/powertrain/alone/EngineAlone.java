package melons.innocent.powertrain.alone;

import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.moving.Posture;

import java.util.List;

/**
 * An engine by itself, whatever it is and whatever it will be put in: its parts, and how it runs ({@link EngineRuns}),
 * all of the one engine. Whatever has an engine takes it as this, a bench or a vehicle, and has none of it over
 * again.
 *
 * @param <S> what its voice keeps between steps
 */
public interface EngineAlone<S> extends EngineRuns<S> {

    /** Its parts, put together at rest, its crank on the floor. */
    Assembled built();

    /** How high its crank is to be put for all of it to be over the floor, in centimetres. */
    double raised();

    /** Whether {@code part} closes it in, so that what turns inside is seen only through it or without it. */
    boolean closing(Part part);

    /**
     * Where each part that moves has got to with its crank turned {@code degrees} on from rest, its own brake on in
     * {@code braking} of its cylinders.
     */
    Posture turned(double degrees, double braking);

    /**
     * The charges burning in it with its crank turned {@code degrees} on from rest, were each given all the fuel it can
     * be; none where that is not said of it.
     */
    default List<Burning> burning(final double degrees) {
        return List.of();
    }
}
