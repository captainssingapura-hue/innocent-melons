package melons.innocent.frame.running;

import melons.innocent.extended.running.Motor;
import melons.innocent.glm.engine.EngineFigures;
import melons.innocent.glm.engine.Firing;
import melons.innocent.sound.voices.Cylinder;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.Turbine;
import melons.innocent.sound.voices.Voicing;

import java.util.ArrayList;
import java.util.List;

/**
 * An engine under a pickup as the sound engine hears it, whichever it is: each cylinder fires when its own crank and
 * cam have it, into a pipe as long as its own way to where the banks meet, by the block's own spacing: its port, along
 * its bank's manifold to the back, and its bank's branch.
 *
 * <p>The second bank fires 0.97 as strongly as the first, Claude's estimate, as what is said of all its pipes is
 * ({@link Plumbing}).
 *
 * @param name    what it is called
 * @param figures the engine
 * @param pipes   its pipes
 * @param motor   how fast it idles and where it is limited
 * @param turbine what its pipes meet at, if anything
 * @param voicing how it is mixed
 */
record PipedVoice(String name, EngineFigures figures, Pipes pipes, Motor motor, Turbine turbine, Voicing voicing) {

    private static final double SECOND = 0.97;
    private static final double BLOWDOWN = 60;
    private static final double BREATHES = 360;

    /** Its spec. */
    PistonSpec spec() {
        final Firing firing = new Firing(figures);
        final int first = firing.order().getFirst();
        final double from = firing.fires(firing.bank(first), firing.k(first));
        final Plumbing plumbing = new Plumbing(pipes);
        final List<Cylinder> cylinders = new ArrayList<>();
        for (final int n : firing.order()) {
            final int bank = firing.bank(n);
            final double along = (figures.perBank() - 1 - firing.k(n)) * figures.spacing();
            cylinders.add(new Cylinder((firing.fires(bank, firing.k(n)) - from + Firing.CYCLE) % Firing.CYCLE,
                    plumbing.hot(pipes.port() + along + (bank == 0 ? pipes.right() : pipes.left())),
                    bank == 0 ? 1 : SECOND));
        }
        return new PistonSpec(name, Firing.CYCLE, cylinders, plumbing.silencer(), plumbing.tail(), plumbing.intake(),
                motor.idle(), motor.limit(), BLOWDOWN, BREATHES, turbine, voicing);
    }
}
