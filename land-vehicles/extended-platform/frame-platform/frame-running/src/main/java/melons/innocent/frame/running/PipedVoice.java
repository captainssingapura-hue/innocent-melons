package melons.innocent.frame.running;

import melons.innocent.extended.running.Motor;
import melons.innocent.glm.engine.EngineFigures;
import melons.innocent.glm.engine.Firing;
import melons.innocent.sound.voices.Cylinder;
import melons.innocent.sound.voices.PistonSpec;
import melons.innocent.sound.voices.Silencer;
import melons.innocent.sound.voices.Tube;
import melons.innocent.sound.voices.Turbine;
import melons.innocent.sound.voices.Voicing;

import java.util.ArrayList;
import java.util.List;

/**
 * An engine under a pickup as the sound engine hears it, whichever it is: each cylinder fires when its own crank and
 * cam have it, into a pipe as long as its own way to where the banks meet, by the block's own spacing: its port, along
 * its bank's manifold to the back, and its bank's branch.
 *
 * <p>Claude's estimates, the same for every one: how fast sound goes in the gas, 500 m/s in the hot pipes and 420 in
 * the cooler, how much each pipe's ends throw back, and the second bank firing 0.97 as strongly as the first.
 *
 * @param name    what it is called
 * @param figures the engine
 * @param pipes   its pipes
 * @param motor   how fast it idles and where it is limited
 * @param turbine what its pipes meet at, if anything
 * @param voicing how it is mixed
 */
record PipedVoice(String name, EngineFigures figures, Pipes pipes, Motor motor, Turbine turbine, Voicing voicing) {

    private static final double METRE = 100;
    private static final double HOT = 500;
    private static final double WARM = 420;
    private static final double AIR = 343;
    private static final double SECOND = 0.97;
    private static final double BLOWDOWN = 60;
    private static final double BREATHES = 360;

    /** Its spec. */
    PistonSpec spec() {
        final Firing firing = new Firing(figures);
        final int first = firing.order().getFirst();
        final double from = firing.fires(firing.bank(first), firing.k(first));
        final List<Cylinder> cylinders = new ArrayList<>();
        for (final int n : firing.order()) {
            final int bank = firing.bank(n);
            final double along = (figures.perBank() - 1 - firing.k(n)) * figures.spacing();
            cylinders.add(new Cylinder((firing.fires(bank, firing.k(n)) - from + Firing.CYCLE) % Firing.CYCLE,
                    new Tube((pipes.port() + along + (bank == 0 ? pipes.right() : pipes.left())) / METRE, HOT, 0.9,
                            -0.5, 0.6), bank == 0 ? 1 : SECOND));
        }
        return new PistonSpec(name, Firing.CYCLE, cylinders, new Silencer(pipes.room(), pipes.neck(),
                pipes.after() / METRE, WARM, 1.2), new Tube(pipes.tail() / METRE, WARM, -0.4, -0.85, 0.5),
                new Tube(pipes.intake() / METRE, AIR, 0.9, -0.85, 0.6), motor.idle(), motor.limit(), BLOWDOWN,
                BREATHES, turbine, voicing);
    }
}
