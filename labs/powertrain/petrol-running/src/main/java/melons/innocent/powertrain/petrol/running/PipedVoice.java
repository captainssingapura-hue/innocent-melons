package melons.innocent.powertrain.petrol.running;

import melons.innocent.powertrain.alone.Pipes;
import melons.innocent.powertrain.alone.Plumbing;
import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.petrol.Firing;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.sound.voices.Cylinder;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.Turbine;
import melons.innocent.sound.voices.Voicing;

import java.util.ArrayList;
import java.util.List;

/**
 * An engine as the sound engine hears it, whichever it is: each cylinder fires when its own crank and cam have it,
 * into a pipe as long as its own way to where the banks meet, by the block's own spacing: its port, along its bank's
 * manifold to where that gathers, and its bank's branch.
 *
 * <p>The second bank fires 0.97 as strongly as the first, Claude's estimate, as what is said of all its pipes is
 * ({@link Plumbing}).
 *
 * @param name    what it is called
 * @param figures the engine
 * @param pipes   its pipes
 * @param meets   where along a bank its cylinders' pipes gather
 * @param motor   how fast it idles and where it is limited
 * @param turbine what its pipes meet at, if anything
 * @param voicing how it is mixed
 * @param dulls   over how many hertz what is packed in its silencer soaks up the sound
 */
public record PipedVoice(String name, EngineFigures figures, Pipes pipes, Meets meets, Motor motor, Turbine turbine,
                         Voicing voicing, double dulls) {

    /** One with nothing packed in its silencer. */
    public PipedVoice(final String name, final EngineFigures figures, final Pipes pipes, final Meets meets,
                      final Motor motor, final Turbine turbine, final Voicing voicing) {
        this(name, figures, pipes, meets, motor, turbine, voicing, Double.POSITIVE_INFINITY);
    }

    /** Where along a bank its manifold gathers its cylinders' pipes. */
    public enum Meets {
        /** At its back end, on the way to a pipe under the car. */
        BACK,
        /** At its middle, by a turbocharger there. */
        MIDDLE
    }

    private static final double SECOND = 0.97;
    private static final double BLOWDOWN = 60;
    private static final double BREATHES = 360;

    /** Its spec. */
    public PistonSpec spec() {
        final Firing firing = new Firing(figures);
        final int first = firing.order().getFirst();
        final double from = firing.fires(firing.bank(first), firing.k(first));
        final Plumbing plumbing = new Plumbing(pipes);
        final List<Cylinder> cylinders = new ArrayList<>();
        for (final int n : firing.order()) {
            final int bank = firing.bank(n);
            final double along = switch (meets) {
                case BACK -> figures.perBank() - 1 - firing.k(n);
                case MIDDLE -> Math.abs(firing.k(n) - (figures.perBank() - 1) / 2.0);
            } * figures.spacing();
            cylinders.add(new Cylinder((firing.fires(bank, firing.k(n)) - from + Firing.CYCLE) % Firing.CYCLE,
                    plumbing.hot(pipes.port() + along + (bank == 0 ? pipes.right() : pipes.left())),
                    bank == 0 ? 1 : SECOND));
        }
        return new PistonSpec(name, Firing.CYCLE, cylinders, plumbing.silencer(dulls), plumbing.tail(),
                plumbing.intake(), motor.idle(), motor.limit(), BLOWDOWN, BREATHES, turbine, voicing);
    }
}
